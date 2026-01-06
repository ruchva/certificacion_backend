package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.CargaDocumentoFirmadoRezagadoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosActaAutorizacionDistritoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosActaAutorizacionEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosActaAutorizacionUnidadEducativaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.EstudiantesService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.RezagadosDocumentosService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.StorageService;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.TipoCargaArchivosEnum;
import com.minedu.planificacion.diploma.diploma_backend.domain.events.ActaFirmadaCargadaRezagadoEvent;
import com.minedu.planificacion.diploma.diploma_backend.domain.interfaces.HttpService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseDocumentsModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UrlModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.config.AppConfig;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.DocumentoRevisionRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.RezagadosDocumentosRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RezagadosDocumentosServiceImpl implements RezagadosDocumentosService {
    private final RezagadosDocumentosRepository rezagadosDocumentosRepository;
    private final StorageService storageService;

    private final DocumentoRevisionRepository documentoRevisionRepository;

     private final ApplicationEventPublisher eventPublisher;

    private final AppConfig appConfig;
    private final HttpService httpClient;
    private final EstudiantesService estudiantesService;

    @Value("${app.s3.bucket-name}")
    private String BUCKET_NAME;

     private static final int EXPIRATION_HOURS = 1;

    @Override
    public UrlModel generarDocumentoActaAutorizacionDirector(String codigoRude) {
        InformacionEstudianteDto est = estudiantesService.informacionEstudianteById(codigoRude);

        String documentosApi = appConfig.getDocumentos().getApi();
        String pathRequest = String.format(
            "/documentos/declaracion-jurada-revision-tramites/rezagados/%s",
            URLEncoder.encode(codigoRude, StandardCharsets.UTF_8)
        );

        ResponseModel<ResponseDocumentsModel> response = httpClient.executePostRequest(
            documentosApi, pathRequest, est, ResponseDocumentsModel.class
        );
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

        documentoRevisionRepository.desactivarDocumentosAnteriores("DECLARACION_JURADA_REVISION_TRAMITES_REZAGADO", fileName, 0);
        documentoRevisionRepository.insertDocumentoRevision("DECLARACION_JURADA_REVISION_TRAMITES_REZAGADO", fileName, path, "Application/pdf", 0, "DIR", "ACTIVO");
        return response.getDatos().getData();
    }

    @Override
    public UrlModel cargarDeclaracionJuradaRevisionTramites(
        String usuario,
        String rol,
        TipoCargaArchivosEnum tipo,
        CargaDocumentoFirmadoRezagadoDto datos,
        MultipartFile archivo
    ) {
        log.info("Iniciando carga de archivo");

        if (TipoCargaArchivosEnum.ACTA_FIRMADA.equals(tipo)) {
            throw new IllegalArgumentException("Permiso no aceptado: no puede subir este tipo de archivo");
        }

        UrlModel urlModel = new UrlModel();

        String fileName = String.format("firmado_declaracion_jurada_revision_tramite_%s.pdf", datos.getCodigoRude());
        String filePathDest = String.format("%s/%s/rezagados/%s",
            datos.getGestion(),
            datos.getNombreDepartamento(),
            fileName
        );

        Path destino = Paths.get(System.getProperty("java.io.tmpdir"), fileName);

        try {
            Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            storageService.uploadFile(BUCKET_NAME, destino.toFile(), filePathDest);

            documentoRevisionRepository.desactivarDocumentosAnteriores(
                "FIRMADO_DECLARACION_JURADA_REVISION_TRAMITE_REZAGADO",
                filePathDest,
                0
            );

            documentoRevisionRepository.insertDocumentoRevision(
                "FIRMADO_DECLARACION_JURADA_REVISION_TRAMITE_REZAGADO",
                fileName,
                filePathDest,
                "application/pdf",
                0,
                "DIR",
                "ACTIVO"
            );

            String signedUrl = verImagen(filePathDest);
            urlModel.setUrl(signedUrl);
            log.info("Iniciando evento para generar los diplomas para distrito {} y gestión {}", datos.getCodigoRude(), datos.getGestion());

            return urlModel;

        } catch (IOException e) {
            log.error("Error al guardar temporalmente el archivo {}", filePathDest, e);
            throw new RuntimeException("Error al guardar el archivo temporalmente: " + e.getMessage(), e);

        } catch (Exception e) {
            log.error("Error al cargar archivo a S3 o registrar en BD {}", filePathDest, e);
            throw new RuntimeException("Error durante la carga del archivo: " + e.getMessage(), e);

        } finally {
            try {
                Files.deleteIfExists(destino);
            } catch (IOException ex) {
                log.warn("No se pudo eliminar el archivo temporal {}", destino, ex);
            }
        }
    }

    @Override
    public UrlModel generarDocumentoActaAutorizacion(String codigoRude) {
        Map<String, Object> estudiante = rezagadosDocumentosRepository.estudiante(codigoRude);

        RezagadosActaAutorizacionDistritoDto datosActa = obtenerDatosActaAutorizacion(estudiante);

        Integer gestion = (Integer) estudiante.get("gestion");
        String nombreDepartamento = (String) estudiante.get("nombre_departamento_ue");
        Integer codigoDistrito = (Integer) estudiante.get("codigo_distrito");
        String nombreDistrito = (String) estudiante.get("nombre_distrito");

        String documentosApi = appConfig.getDocumentos().getApi();
        String pathRequest = String.format(
            "/documentos/acta-autorizacion-emision-diplomas/rezagado/%s?gestion=%s&nombreDepartamento=%s&codigoDistrito=%s&nombreDistrito=%s", 
            URLEncoder.encode(codigoRude, StandardCharsets.UTF_8),
            URLEncoder.encode(String.valueOf(gestion), StandardCharsets.UTF_8),
            URLEncoder.encode(nombreDepartamento, StandardCharsets.UTF_8),
            URLEncoder.encode(String.valueOf(codigoDistrito), StandardCharsets.UTF_8),
            URLEncoder.encode(nombreDistrito, StandardCharsets.UTF_8)
        );
        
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

        documentoRevisionRepository.desactivarDocumentosAnteriores("ACTA_AUTORIZACION_EMISION_DIPLOMAS_REZAGADO", fileName, 0);
        documentoRevisionRepository.insertDocumentoRevision("ACTA_AUTORIZACION_EMISION_DIPLOMAS_REZAGADO", fileName, path, "Application/pdf", 0, "RESLEG", "ACTIVO");
        return response.getDatos().getData();
    }

    public RezagadosActaAutorizacionDistritoDto obtenerDatosActaAutorizacion(Map<String, Object> estudiante) {
        String codRude = (String) estudiante.get("codigo_rude");
        String cedula = (String) estudiante.get("cedula");
        String apPaterno = (String) estudiante.get("ap_paterno");
        String apMaterno = (String) estudiante.get("ap_materno");
        String nombres = (String) estudiante.get("nombre");
        Boolean foto = (Boolean) estudiante.get("archivo_foto_digital_estado");
        Boolean declaracion = (Boolean) estudiante.get("archivo_declaracion_jurada_firmada_estado");
        String estadoMatricula = (String) estudiante.get("estado_matricula");

        Integer codigoRue = (Integer) estudiante.get("cod_ue_id");
        String nombreUnidadEducativa = (String) estudiante.get("nombre_unidad_educativa");

        String nombreDepartamento = (String) estudiante.get("nombre_departamento_ue");
        String nombreDistrito = (String) estudiante.get("nombre_distrito");

        RezagadosActaAutorizacionEstudianteDto est = new RezagadosActaAutorizacionEstudianteDto();
        est.setCodigoRude(codRude);
        est.setCedula(cedula);
        est.setApPaterno(apPaterno);
        est.setApMaterno(apMaterno);
        est.setNombre(nombres);
        est.setArchivoFotoDigitalEstado(foto);
        est.setArchivoDeclaracionJuradaFirmadaEstado(declaracion);
        est.setEstadoMatricula(estadoMatricula);

        RezagadosActaAutorizacionUnidadEducativaDto ue = new RezagadosActaAutorizacionUnidadEducativaDto();
        ue.setCodigoRue(codigoRue);
        ue.setNombreUnidadEducativa(nombreUnidadEducativa);
        ue.setEstudiantes(List.of(est));

        RezagadosActaAutorizacionDistritoDto distrito = new RezagadosActaAutorizacionDistritoDto();
        distrito.setNombreDepartamento(nombreDepartamento);
        distrito.setSiglaDepartamento("");
        distrito.setNombreDistrito(nombreDistrito);
        distrito.setUnidadesEducativas(List.of(ue));

        return distrito;
    }

    @Override
    public UrlModel cargarArchivoActaRezagado(
        String usuario,
        String rol,
        TipoCargaArchivosEnum tipo,
        CargaDocumentoFirmadoRezagadoDto datos,
        MultipartFile archivo
    ) {

        log.info("Iniciando carga de archivo de acta firmada para distrito {} y gestión {} por usuario {} con rol {}",
        datos.getCodigoRude(), datos.getGestion(), usuario, rol);

        if (!TipoCargaArchivosEnum.ACTA_FIRMADA.equals(tipo)) {
            throw new IllegalArgumentException("Permiso no aceptado: no puede subir este tipo de archivo");
        }

        UrlModel urlModel = new UrlModel();

        String fileName = String.format("firmado_acta_autorizacion_emision_distrito_rezagado_%s.pdf", datos.getCodigoRude());
        String filePathDest = String.format("%s/%s/rezagados/%s",
            datos.getGestion(),
            datos.getNombreDepartamento(),
            fileName
        );

        Path destino = Paths.get(System.getProperty("java.io.tmpdir"), fileName);

        try {
            Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            storageService.uploadFile(BUCKET_NAME, destino.toFile(), filePathDest);

            documentoRevisionRepository.desactivarDocumentosAnteriores(
                "FIRMADO_ACTA_AUTORIZACION_EMISION_DIPLOMAS_DISTRITO_REZAGADO",
                filePathDest,
                0
            );

            documentoRevisionRepository.insertDocumentoRevision(
                "FIRMADO_ACTA_AUTORIZACION_EMISION_DIPLOMAS_DISTRITO_REZAGADO",
                fileName,
                filePathDest,
                "application/pdf",
                0,
                "RESLEG",
                "ACTIVO"
            );

            String signedUrl = this.verImagen(filePathDest);
            urlModel.setUrl(signedUrl);
            log.info("Iniciando evento para generar los diplomas para distrito {} y gestión {}", datos.getCodigoRude(), datos.getGestion());

            eventPublisher.publishEvent(
                new ActaFirmadaCargadaRezagadoEvent(
                    datos.getCodigoRude(),
                    datos.getGestion()
                )
            );

            return urlModel;

        } catch (IOException e) {
            log.error("Error al guardar temporalmente el archivo {}", filePathDest, e);
            throw new RuntimeException("Error al guardar el archivo temporalmente: " + e.getMessage(), e);

        } catch (Exception e) {
            log.error("Error al cargar archivo a S3 o registrar en BD {}", filePathDest, e);
            throw new RuntimeException("Error durante la carga del archivo: " + e.getMessage(), e);

        } finally {
            try {
                Files.deleteIfExists(destino);
            } catch (IOException ex) {
                log.warn("No se pudo eliminar el archivo temporal {}", destino, ex);
            }
        }
    }

    @Override
    public RezagadosActaAutorizacionDistritoDto obtenerDatosActaAutorizacionRezagado(String codigoRude) {
        Map<String, Object> estudiante = rezagadosDocumentosRepository.estudiante(codigoRude);
        return obtenerDatosActaAutorizacion(estudiante);
    }

    public String verImagen(final String filePath) {
        String urlFoto = "";
        try {
            return storageService.generateSignedUrl(BUCKET_NAME, filePath, EXPIRATION_HOURS);
        } catch (Exception e) {
            log.error("Error al obtener imágenes del filePath ID={}", filePath, e);
        }
        return urlFoto;
    }
}
