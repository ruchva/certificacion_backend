package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.ActaAutorizacionDistritoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ActaAutorizacionEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ActaAutorizacionUnidadEducativaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionDistritoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.DocumentosService;
import com.minedu.planificacion.diploma.diploma_backend.domain.interfaces.HttpService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseDocumentsModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UrlModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.config.AppConfig;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.InformacionEstudianteProjection;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.DocumentoRevisionRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.RezagadosDocumentosRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UbicacionesRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UnidadesEducativasRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentosServiceImpl implements DocumentosService {

    private final AppConfig appConfig;
    private final HttpService httpClient;
    private final DocumentoRevisionRepository documentoRevisionRepository;
    private final UnidadesEducativasRepository unidadesEducativasRepository;
    private final UbicacionesRepository ubicacionesRepository;
    private final RezagadosDocumentosRepository rezagadosDocumentosRepository;

    @Override
    public UrlModel declaracionJuradaRevisionTramites(int codigoRue, String paralelo) {
        String urlApi = appConfig.getDocumentos().getApi();
        String path = String.format("/documentos/declaracion-jurada-revision-tramites/unidad-educativa/%d?paralelo=%s", codigoRue, paralelo);

        ResponseModel<ResponseDocumentsModel> response = httpClient.executePostRequest(urlApi, path, null, ResponseDocumentsModel.class);

        return response.getDatos().getData();
    }

    @Override
    public UrlModel actaAutorizacionEmisionDiplomas(int idDistrito, String rol) {
        String documentosApi = appConfig.getDocumentos().getApi();
        String pathRequest = "/documentos/acta-autorizacion-emision-diplomas/distrito/" + idDistrito;

        String estadoMatricula = "EFECTIVO"; // Considerando solo estudiantes efectivos
        if (rol.equals("JL") || rol.equals("DDEP") || rol.equals("RESLEG")) {
            estadoMatricula = "PROMOVIDO"; // Incluir promovidos para JL y DDEP
        }

        ActaAutorizacionDistritoDto datosActa = obtenerDatosActaAutorizacion(idDistrito, estadoMatricula);

        ResponseModel<ResponseDocumentsModel> response = httpClient.executePostRequest(documentosApi, pathRequest, datosActa, ResponseDocumentsModel.class);
        UrlModel urlModel = response.getDatos().getData();
        URL urlObject = null;
        try {
            urlObject = URI.create(urlModel.getUrl()).toURL();
        } catch (IllegalArgumentException | MalformedURLException e) {
            log.error("Error al obtener el nombre del archivo: {}", e.getMessage());
        }

        String path = "";
        if (urlObject != null) {
            path = urlObject.getPath();
        }
        String[] parts = path.split("/", 3);

        String fileName = "";
        if (parts.length > 1) {
            fileName = Paths.get(parts[2]).getFileName().toString();
            path = parts[2];
        } else {
            fileName = Paths.get(path).getFileName().toString();
        }
        documentoRevisionRepository.desactivarDocumentosAnteriores("ACTA_AUTORIZACION_EMISION_DIPLOMAS", fileName, 0);
        documentoRevisionRepository.insertDocumentoRevision("ACTA_AUTORIZACION_EMISION_DIPLOMAS", fileName, path,
                "Application/pdf", 0, "RESLEG", "ACTIVO");
        return response.getDatos().getData();
    }

    @Override
    public UrlModel formularioEntregaRecepcion(int codigoRue) {
        String urlApi = appConfig.getDocumentos().getApi();
        String path = "/documentos/formulario-entrega-recepcion/unidad-educativa/" + codigoRue;

        ResponseModel<ResponseDocumentsModel> response = httpClient.executePostRequest(urlApi, path, null, ResponseDocumentsModel.class);

        String nombreArchivo = response.getDatos().getData().getNombreArchivo();
        String pathArchivo = response.getDatos().getData().getPathArchivo();

        documentoRevisionRepository.desactivarDocumentosAnteriores("FORMULARIO_ENTREGA_RECEPCION_DIPLOMAS", nombreArchivo, 0);
        documentoRevisionRepository.insertDocumentoRevision("FORMULARIO_ENTREGA_RECEPCION_DIPLOMAS", nombreArchivo, pathArchivo,"Application/pdf", 0, "TECSDE", "ACTIVO");

        return response.getDatos().getData();
    }

    @Override
    public ActaAutorizacionDistritoDto obtenerDatosActaAutorizacion(int idDistrito, String estadoMatricula) {
        InformacionDistritoDto infoDistrito = ubicacionesRepository.buscarInformacionDistrito(idDistrito);

        if (infoDistrito == null) {
            throw new IllegalArgumentException("No se encontró información para el distrito " + idDistrito);
        }

        List<InformacionEstudianteProjection> estudiantes = unidadesEducativasRepository.obtenerEstudiantesPorDistrito(idDistrito, estadoMatricula);
        System.out.println(estudiantes);
        Map<Integer, ActaAutorizacionUnidadEducativaDto> unidades = new LinkedHashMap<>();

        for (InformacionEstudianteProjection estudiante : estudiantes) {
            Integer codigoRue = estudiante.getCodigoRue();
            ActaAutorizacionUnidadEducativaDto unidad = unidades.computeIfAbsent(codigoRue, key -> {
                ActaAutorizacionUnidadEducativaDto dto = new ActaAutorizacionUnidadEducativaDto();
                dto.setCodigoRue(codigoRue);
                dto.setNombreUnidadEducativa(estudiante.getNombreUnidadEducativa());
                dto.setEstudiantes(new ArrayList<>());
                return dto;
            });

            unidad.getEstudiantes().add(mapearEstudiante(estudiante));
        }

        ActaAutorizacionDistritoDto dto = new ActaAutorizacionDistritoDto();
        dto.setNombreDepartamento(infoDistrito.getNombreDepartamento());
        dto.setSiglaDepartamento(infoDistrito.getSigla());
        dto.setNombreDistrito(infoDistrito.getNombreDistrito());
        dto.setUnidadesEducativas(new ArrayList<>(unidades.values()));

        return dto;
    }

    private ActaAutorizacionEstudianteDto mapearEstudiante(InformacionEstudianteProjection estudiante) {
        ActaAutorizacionEstudianteDto dto = new ActaAutorizacionEstudianteDto();
        dto.setCodigoRude(estudiante.getCodigoRude());
        dto.setCedula(estudiante.getCedula());
        dto.setApPaterno(estudiante.getApPaterno());
        dto.setApMaterno(estudiante.getApMaterno());
        dto.setNombre(estudiante.getNombre());
        dto.setArchivoFotoDigitalEstado(Boolean.TRUE.equals(estudiante.getArchivoFotoDigitalEstado()));
        dto.setArchivoDeclaracionJuradaFirmadaEstado(Boolean.TRUE.equals(estudiante.getArchivoDeclaracionJuradaFirmadaEstado()));
        dto.setEstadoMatricula(estudiante.getEstadoMatricula());
        return dto;
    }
}
