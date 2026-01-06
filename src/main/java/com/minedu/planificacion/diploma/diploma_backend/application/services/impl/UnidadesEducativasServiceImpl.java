package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.DocumentosEstudiantesPorRueDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ListaDocumentosEstudiantesPorRueDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.PersonasDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.RespuestaDocumentosEstudiantesPorRueDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaEstadisticaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaParaleloDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UsuarioInformacionDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.totalEstudiantesByParaleloDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.StorageService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.UnidadesEducativasService;
import com.minedu.planificacion.diploma.diploma_backend.domain.interfaces.HttpService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.config.AppConfig;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.InformacionEstudianteMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.InformacionEstudianteProjection;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.UnidadEducativaProjection;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.ParaleloRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UnidadesEducativasRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UsuarioRepository;
import com.minedu.planificacion.diploma.diploma_backend.presentation.responses.UnidadesEducativasDescargarDeclaracionJuaradaResponse;
import com.minedu.planificacion.diploma.diploma_backend.presentation.responses.UnidadesEducativasResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UnidadesEducativasServiceImpl implements UnidadesEducativasService {

    private final UnidadesEducativasRepository unidadesEducativasRepository;
    private final UsuarioRepository usuarioRepository;
    private final ParaleloRepository paraleloRepository;
    private final DeclaracionJuradaQueueService declaracionJuradaQueueService;
    private final StorageService storageService;
    private final AppConfig appConfig;
    private final InformacionEstudianteMapper informacionEstudianteMapper;
    private final UnidadEducativaEstudianteQueryService unidadEducativaEstudianteQueryService;
    private final HttpService httpClient;

    @Override
    public PersonasDto obtenerUnidadesEducativasPorUserName(final String userName, final Long idRolActivo) {
        UsuarioInformacionDto persona = usuarioRepository.buscarInformacionUsuario(userName, idRolActivo);
        if (persona == null) {
            log.warn("No se encontró información para el usuario {}", userName);
            return null;
        }
        PersonasDto per = new PersonasDto();
        per.setId(persona.getIdPersona());
        per.setNombres(persona.getNombres());
        per.setPrimerApellido(persona.getPrimerApellido());
        per.setSegundoApellido(persona.getSegundoApellido());
        per.setDepartamento(persona.getNombreDepartamento());
        per.setDistrito(persona.getNombreDistrito());

        List<UnidadEducativaProjection> proyecciones = Optional
                .ofNullable(unidadesEducativasRepository.findByPersonaId(persona.getIdPersona()))
                .orElseGet(Collections::emptyList);

        List<UnidadEducativaParaleloDto> unidadesEducativas = proyecciones.stream()
                .map(this::mapearUnidadEducativaConParalelos)
                .collect(Collectors.toList());

        per.setUnidadesEducativas(unidadesEducativas);
        return per;
    }

    @Override
    public UnidadesEducativasResponse obtenerEstudiantesFormateadosFilter(String userName, int codigoRue,
            String idParalelo, Integer limit, Integer index, String search) {

        String paraleloNormalizado = idParalelo != null ? idParalelo.trim() : "";
        String criterioBusqueda = search != null ? search.trim() : "";
        int pageSize = normalizarLimite(limit);
        int pageIndex = normalizarPagina(index);
        int inicio = (pageIndex - 1) * pageSize;

        totalEstudiantesByParaleloDto total = unidadesEducativasRepository
                .totalEstudiantesByUnidadYParalelo(codigoRue, paraleloNormalizado, criterioBusqueda);
        int totalRegistros = extraerTotalRegistros(total);
        int totalPaginas = (int) Math.ceil(totalRegistros / (double) pageSize);

        List<InformacionEstudianteProjection> estudiantes = Optional
                .ofNullable(unidadesEducativasRepository.findEstudiantesByUnidadYParaleloFiltrado(codigoRue,
                        paraleloNormalizado, pageSize, inicio, criterioBusqueda))
                .orElseGet(Collections::emptyList);

        UnidadesEducativasResponse response = new UnidadesEducativasResponse();
        response.setListaEstudiantes(informacionEstudianteMapper.toDto(estudiantes));
        response.setRangoIndex(totalPaginas > 0 ? String.format("%s-%s", 1, totalPaginas) : "1-0");
        response.setTotalRegistros(String.valueOf(totalRegistros));
        return response;
    }

    @Override
    public ResponseModel<UnidadesEducativasDescargarDeclaracionJuaradaResponse> obtenerEstudiantesPorParalelo(
            int codigoRue, String idParalelo, String rude) {
        try {
            String paralelo = idParalelo != null ? idParalelo.trim() : "";
            String rudeNormalizado = rude != null ? rude.trim() : "";
            List<ListaDocumentosEstudiantesPorRueDto> listaEstudiantes;

            if (rudeNormalizado.isBlank()) {
                listaEstudiantes = unidadesEducativasRepository.listaDocumentosEstudiantesPorRue(codigoRue, paralelo);
            } else {
                listaEstudiantes = unidadesEducativasRepository.listaDocumentosEstudiantesPorRude(codigoRue, paralelo,
                        rudeNormalizado);
            }

            if (listaEstudiantes == null || listaEstudiantes.isEmpty()) {
                log.info("Generando Declaraciones juradas para el colegio {}", codigoRue);
                declaracionJuradaQueueService.encolarTrabajosDeclaracionJuradaPorColegio(codigoRue);

                log.warn("No se encontraron estudiantes para la unidad educativa {} paralelo {}", codigoRue, paralelo);
                return ResponseModel
                        .exito("Generando Declaraciones Juradas. Aguarde unos momentos antes de reintentar.");
            }

            if (!existenDeclaracionesFirmadas(listaEstudiantes)) {
                log.info("Declaraciones juradas no disponibles en S3 para el colegio {} paralelo {}", codigoRue,
                        paralelo);
                declaracionJuradaQueueService.encolarTrabajosDeclaracionJuradaPorColegio(codigoRue);

                log.warn("Faltan archivos de declaraciones juradas en S3 para la unidad educativa {} paralelo {}",
                        codigoRue,
                        paralelo);
                return ResponseModel
                        .exito("Generando Declaraciones Juradas. Aguarde unos momentos antes de reintentar.");

            }

            DocumentosEstudiantesPorRueDto lista = new DocumentosEstudiantesPorRueDto();
            lista.setLista(listaEstudiantes);

            String baseUrl = Optional.ofNullable(appConfig.getDocumentos())
                    .map(AppConfig.DocumentosConfig::getApi)
                    .orElse("");
            if (baseUrl.isBlank()) {
                log.error("No se configuró la URL base del servicio de documentos");
                return ResponseModel.error("Servicio de documentos no configurado",
                        HttpStatus.INTERNAL_SERVER_ERROR.value());
            }

            String url = String.format("/declaraciones-juradas/unidades-educativas/%d", codigoRue);

            // Solicita al servicio de documentos la generación del archivo para la unidad
            // educativa
            ResponseModel<RespuestaDocumentosEstudiantesPorRueDto> respuestaServicio = httpClient.executePostRequest(
                    baseUrl,
                    url,
                    lista,
                    RespuestaDocumentosEstudiantesPorRueDto.class);

            if (!respuestaServicio.isExitoso()) {
                int estadoError = respuestaServicio.getEstado() != null ? respuestaServicio.getEstado()
                        : HttpStatus.BAD_GATEWAY.value();
                String mensajeError = respuestaServicio.getMensaje() != null ? respuestaServicio.getMensaje()
                        : "Error al generar la declaración jurada";
                log.error("Solicitud a documentos fallida para la unidad educativa {} (status {}). Mensaje: {}",
                        codigoRue, respuestaServicio.getEstado(), respuestaServicio.getMensaje());
                return ResponseModel.error(mensajeError, estadoError, respuestaServicio.getDetalleError());
            }

            RespuestaDocumentosEstudiantesPorRueDto respuestaurls = respuestaServicio.getDatos();
            if (respuestaurls == null || respuestaurls.getData() == null || respuestaurls.getData().isBlank()) {
                log.warn("Respuesta sin data para la unidad educativa {}. Mensaje: {}", codigoRue,
                        respuestaServicio.getMensaje());
                return ResponseModel.error("La respuesta del servicio externo no contiene datos",
                        HttpStatus.BAD_GATEWAY.value());
            }

            UnidadesEducativasDescargarDeclaracionJuaradaResponse respuesta = new UnidadesEducativasDescargarDeclaracionJuaradaResponse();
            respuesta.setUrl(respuestaurls.getData());

            return ResponseModel.exito("URL generada exitosamente", respuesta);
        } catch (Exception e) {
            log.error("Error al solicitar documentos para la unidad educativa {}", codigoRue, e);
            return ResponseModel.error("No se pudo generar las declaraciones juradas",
                    HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    public UnidadEducativaEstadisticaDto obtenerEstadisticas(int codigoRue) {
        return unidadesEducativasRepository.obtenerEstadisticas(codigoRue);
    }

    public UnidadEducativaEstudianteDto getEstudiantes(int codigoRue) {
        return unidadEducativaEstudianteQueryService.obtenerEstudiantesPorCodigoRue(codigoRue);
    }

    private UnidadEducativaParaleloDto mapearUnidadEducativaConParalelos(UnidadEducativaProjection projection) {
        UnidadEducativaParaleloDto dto = new UnidadEducativaParaleloDto();
        dto.setCodigoRue(projection.getRueUnidadEducativa());
        dto.setNombre(projection.getNombre());
        dto.setDireccion("");
        dto.setIdDistrito(0);

        Integer cantidad = paraleloRepository.findParalelosByUnidadEducativaId(projection.getRueUnidadEducativa());
        int cantidadParalelos = cantidad != null ? cantidad : 0;

        List<String> paralelos = IntStream.range(0, cantidadParalelos)
                .mapToObj(i -> String.valueOf((char) ('A' + i)))
                .collect(Collectors.toCollection(ArrayList::new));

        dto.setParalelos(paralelos);
        return dto;
    }

    private int normalizarLimite(Integer limite) {
        int valor = (limite == null || limite < 1) ? 10 : limite;
        return Math.min(valor, 100);
    }

    private int normalizarPagina(Integer pagina) {
        return (pagina == null || pagina < 1) ? 1 : pagina;
    }

    private int extraerTotalRegistros(totalEstudiantesByParaleloDto total) {
        if (total == null || total.getTotal() == null) {
            return 0;
        }
        try {
            return Integer.parseInt(total.getTotal());
        } catch (NumberFormatException ex) {
            log.warn("No se pudo interpretar el total de registros: {}", total.getTotal());
            return 0;
        }
    }

    private boolean existenDeclaracionesFirmadas(List<ListaDocumentosEstudiantesPorRueDto> listaEstudiantes) {
        return listaEstudiantes.stream()
                .map(ListaDocumentosEstudiantesPorRueDto::getFilepath)
                .allMatch(this::archivoDisponibleEnStorage);
    }

    private boolean archivoDisponibleEnStorage(String s3Key) {
        if (s3Key == null || s3Key.isBlank()) {
            return false;
        }
        return storageService.checkFileExist(s3Key);
    }
}
