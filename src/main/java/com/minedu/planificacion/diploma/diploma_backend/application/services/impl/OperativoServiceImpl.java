package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.SolicitudFirmaUrlDTO;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaEstudiantesDeclaracionJuradaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.OperativoService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.config.AppConfig;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.http.HttpClientImpl;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UnidadesEducativasRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementación del servicio para operaciones operativas del sistema de
 * diplomas.
 *
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperativoServiceImpl implements OperativoService {

    private final UnidadesEducativasRepository unidadesEducativasRepository;
    private final DeclaracionJuradaQueueService declaracionJuradaQueueService;
    private final RedisJobQueueImpl redisJobQueue;
    private final HttpClientImpl httpClient;
    private final AppConfig appConfig;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public void generarDeclaracionJuradaMasivaPorCodigoRue(int codigoRue) {
        log.info("Iniciando generación masiva de declaraciones juradas para código RUE: {}", codigoRue);

        validateCodigoRue(codigoRue);

        try {
            List<UnidadEducativaEstudiantesDeclaracionJuradaDto> estudiantes = obtenerEstudiantesParaDeclaracionJurada(codigoRue);

            if (estudiantes.isEmpty()) {
                log.warn("No se encontraron estudiantes para la unidad educativa con código RUE: {}", codigoRue);
                return;
            }

            log.info("Procesando {} estudiantes para la unidad educativa con código RUE: {}", estudiantes.size(), codigoRue);

            int trabajosEncolados = encolarTrabajosDeclaracionJurada(estudiantes);

            log.info("Se encolaron {} trabajos de declaración jurada para código RUE: {}", trabajosEncolados, codigoRue);

        } catch (Exception e) {
            log.error("Error al generar declaraciones juradas masivas para código RUE {}: {}", codigoRue, e.getMessage(), e);
            throw new RuntimeException("Error al procesar declaraciones juradas para código RUE: " + codigoRue, e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public void generarDeclaracionJuradaMasiva() {
        log.info("Iniciando generación masiva de declaraciones juradas para todas las unidades educativas");

        try {
            List<UnidadEducativaDto> unidadesEducativas = obtenerTodasLasUnidadesEducativas();

            if (unidadesEducativas.isEmpty()) {
                log.warn("No se encontraron unidades educativas en el sistema");
                return;
            }

            log.info("Procesando {} unidades educativas para generación masiva de declaraciones juradas",
                    unidadesEducativas.size());

            int unidadesProcesadas = 0;
            int unidadesConError = 0;

            for (UnidadEducativaDto unidadEducativa : unidadesEducativas) {
                try {
                    int codigoRue = unidadEducativa.getCodigoRue();
                    generarDeclaracionJuradaMasivaPorCodigoRue(codigoRue);
                    unidadesProcesadas++;

                    log.debug("Unidad educativa procesada: {} (RUE: {})",
                            unidadEducativa.getNombre(), codigoRue);

                } catch (Exception e) {
                    unidadesConError++;
                    log.error("Error al procesar unidad educativa {} (RUE: {}): {}",
                            unidadEducativa.getNombre(), unidadEducativa.getCodigoRue(), e.getMessage(), e);
                }
            }

            log.info("Generación masiva completada. Unidades procesadas: {}, Unidades con error: {}",
                    unidadesProcesadas, unidadesConError);

        } catch (Exception e) {
            log.error("Error crítico en generación masiva de declaraciones juradas: {}", e.getMessage(), e);
            throw new RuntimeException("Error al procesar generación masiva de declaraciones juradas", e);
        }
    }

    /**
     * Valida que el código RUE sea válido.
     *
     * @param codigoRue Código RUE a validar
     * @throws IllegalArgumentException si el código RUE es inválido
     */
    private void validateCodigoRue(int codigoRue) {
        if (codigoRue == 0) {
            throw new IllegalArgumentException("El código RUE debe ser mayor a 0");
        }
    }

    /**
     * Obtiene los estudiantes que requieren declaración jurada para una unidad
     * educativa.
     *
     * @param codigoRue Código RUE de la unidad educativa
     * @return Lista de estudiantes que requieren declaración jurada
     */
    private List<UnidadEducativaEstudiantesDeclaracionJuradaDto> obtenerEstudiantesParaDeclaracionJurada(int codigoRue) {
        return unidadesEducativasRepository.listaEstudiantesDeclaracionJurada(codigoRue);
    }

    /**
     * Obtiene todas las unidades educativas del sistema.
     *
     * @return Lista de todas las unidades educativas
     */
    private List<UnidadEducativaDto> obtenerTodasLasUnidadesEducativas() {
        return unidadesEducativasRepository.obtenerTodasLasUnidadesEducativas();
    }

    /**
     * Encola trabajos de declaración jurada para una lista de estudiantes.
     *
     * @param estudiantes Lista de estudiantes para procesar
     * @return Número de trabajos encolados exitosamente
     */
    private int encolarTrabajosDeclaracionJurada(List<UnidadEducativaEstudiantesDeclaracionJuradaDto> estudiantes) {
        int trabajosEncolados = 0;

        for (UnidadEducativaEstudiantesDeclaracionJuradaDto estudiante : estudiantes) {
            try {
                Map<String, Object> payload = Map.of("idEstudiante", estudiante.getCodigoRude());
                String jobId = redisJobQueue.enqueueJob("declaracionJurada", payload);

                log.debug("Job encolado para estudiante: {} con jobId: {}", estudiante.getCodigoRude(), jobId);
                trabajosEncolados++;

            } catch (Exception e) {
                log.error("Error al encolar trabajo para estudiante {}: {}", estudiante.getCodigoRude(), e.getMessage(), e);
            }
        }

        return trabajosEncolados;
    }

    /**
     * Encola un trabajo de generacion de Declaración Jurada para todos los
     * estudiantes de una unidad educativa específica.
     *
     * @param codigoRue Codigo RUE de la unidad educativa
     * @return Numero de estudiantes encolados para el procesamiento
     */
    public int encolarTrabajosDeclaracionJuradaPorColegio(int codigoRue) {
        return declaracionJuradaQueueService.encolarTrabajosDeclaracionJuradaPorColegio(codigoRue);
    }

    public String generarDocumentosDbdRv003UnidadEducativa(int codigoRue) {
        log.info("Iniciando generación de documentos DBD-RV-003 para la unidad educativa: {}", codigoRue);

        ResponseModel<JsonNode> response = httpClient.executePostRequest(
                appConfig.getDiplomas().getApi(),
                "/documentos/formulario-entrega-recepcion/unidad-educativa/" + codigoRue,
                null,
                JsonNode.class);
        JsonNode data = response.getDatos();

        return data != null ? data.path("data").path("url").asText() : null;
    }

    @Override
    public String firmarDigital(String codigoPin, String urlDocumento) {
        log.info("Iniciando firma digital para el código PIN: {} y documento: {}", codigoPin, urlDocumento);

        try {

            String nombreArchivo = urlDocumento.substring(urlDocumento.lastIndexOf('/') + 1);

            SolicitudFirmaUrlDTO payload = new SolicitudFirmaUrlDTO(
                "123".toString(),
                urlDocumento,
                nombreArchivo,
                2131,
                codigoPin
            );

            ResponseModel<JsonNode> response = httpClient.executePostRequest(
                    appConfig.getJacobitus().getApi(),
                    "/firmar-url",
                    payload,
                    JsonNode.class);

            if (!response.isExitoso() || response.getDatos() == null) {
                log.error("Error en la firma digital: {}", response.getMensaje());
                return null;
            }

            JsonNode data = response.getDatos();
            String signedPdfUrl = data.path("signed_pdf_url").asText();

            if (signedPdfUrl.isEmpty()) {
                log.error("No se obtuvo URL del documento firmado");
                return null;
            }

            log.info("Firma digital completada exitosamente. URL: {}", signedPdfUrl);
            return signedPdfUrl;

        } catch (Exception e) {
            log.error("Error al realizar firma digital para código PIN {} y documento {}: {}",
                    codigoPin, urlDocumento, e.getMessage(), e);
            return null;
        }
    }
}
