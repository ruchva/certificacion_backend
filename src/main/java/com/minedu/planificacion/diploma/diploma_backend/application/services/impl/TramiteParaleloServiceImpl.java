package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minedu.planificacion.diploma.diploma_backend.application.services.TramiteParaleloService;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.EstadoTramiteEnum;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.EstudianteDocumentoEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.TramiteEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.EstudiantesRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.TramiteRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TramiteParaleloServiceImpl implements TramiteParaleloService {

    private final TramiteRepository tramiteRepository;
    private final EstudiantesRepository estudiantesRepository;

    @Override
    @Transactional
    public Map<String, Integer> derivarParaleloCompleto(int codigoRue, String paralelo, String usuarioDerivacion) {
        log.info("Iniciando derivación de paralelo completo - RUE: {}, Paralelo: {}, Usuario: {}", codigoRue, paralelo, usuarioDerivacion);

        List<String> codigosRude = estudiantesRepository.findCodigosRudeByParalelo(codigoRue, paralelo);

        if (codigosRude.isEmpty()) {
            log.warn("No se encontraron estudiantes para RUE: {} y paralelo: {}", codigoRue, paralelo);
            return Map.of("total", 0, "derivados", 0, "observados", 0, "errores", 0);
        }

        int totalEstudiantes = codigosRude.size();
        int derivados = 0;
        int observados = 0;
        int errores = 0;

        for (String codigoRude : codigosRude) {
            try {
                if (tieneDocumentosCompletos(codigoRude)) {
                    // Derivar a DDE (estado ER - En Revisión)
                    actualizarEstadoTramite(codigoRude, EstadoTramiteEnum.EN_REVISION, usuarioDerivacion);
                    derivados++;
                    log.debug("Estudiante {} derivado correctamente a DDE", codigoRude);
                } else {
                    // Marcar como observado (estado OD - Observado por DDE)
                    actualizarEstadoTramite(codigoRude, EstadoTramiteEnum.REZAGADO, usuarioDerivacion);
                    observados++;
                    log.debug("Estudiante {} marcado como observado por documentos incompletos", codigoRude);
                }
            } catch (Exception e) {
                log.error("Error procesando estudiante {}: {}", codigoRude, e.getMessage());
                errores++;
            }
        }

        Map<String, Integer> resultado = Map.of(
            "total", totalEstudiantes,
            "derivados", derivados,
            "observados", observados,
            "errores", errores
        );

        log.info("Derivación de paralelo completada - RUE: {}, Paralelo: {}, Resultado: {}",
                codigoRue, paralelo, resultado);

        return resultado;
    }

    @Override
    public Map<String, Object> diagnosticarParalelo(int codigoRue, String paralelo) {
        Map<String, Object> diagnostico = new HashMap<>();

        // Obtener estudiantes del paralelo
        List<String> codigosRude = estudiantesRepository.findCodigosRudeByParalelo(codigoRue, paralelo);
        diagnostico.put("totalEstudiantes", codigosRude.size());

        if (codigosRude.isEmpty()) {
            diagnostico.put("mensaje", "No se encontraron estudiantes para este paralelo");
            return diagnostico;
        }

        int conFoto = 0;
        int conDeclaracionFirmada = 0;

        for (String codigoRude : codigosRude) {
            boolean tieneFoto = tieneDocumento(codigoRude, "FOTOGRAFIA");
            boolean tieneDeclaracion = tieneDocumento(codigoRude, "DECLARACION_JURADA_FIRMADA");

            if (tieneFoto) conFoto++;
            if (tieneDeclaracion) conDeclaracionFirmada++;
        }

        int sinFoto = codigosRude.size() - conFoto;
        int sinDeclaracion = codigosRude.size() - conDeclaracionFirmada;

        diagnostico.put("documentosFaltantes", Map.of(
            "estudiantesSinFoto", sinFoto,
            "estudiantesSinDeclaracionFirmada", sinDeclaracion,
            "totalConFoto", conFoto,
            "totalConDeclaracionFirmada", conDeclaracionFirmada
        ));

        return diagnostico;
    }

    /**
     * Verifica si un estudiante tiene todos los documentos requeridos
     */
    private boolean tieneDocumentosCompletos(String codigoRude) {
        boolean tieneFoto = tieneDocumento(codigoRude, "FOTOGRAFIA");
        boolean tieneDeclaracionFirmada = tieneDocumento(codigoRude, "DECLARACION_JURADA_FIRMADA");
        return tieneFoto && tieneDeclaracionFirmada;
    }

    /**
     * Verifica si un estudiante tiene un documento específico
     */
    private boolean tieneDocumento(String codigoRude, String tipoDocumento) {
        EstudianteDocumentoEntity documento = estudiantesRepository
            .findDocumentoPorTipo(codigoRude, tipoDocumento);
        return documento != null && "ACTIVO".equals(documento.getEstado());
    }

    /**
     * Actualiza el estado de un trámite
     */
    private void actualizarEstadoTramite(String codigoRude, EstadoTramiteEnum nuevoEstado, String usuarioModificacion) {
        Optional<TramiteEntity> tramiteOpt = tramiteRepository.findByCodigoRude(codigoRude);

        if (tramiteOpt.isEmpty()) {
            log.warn("No se encontró trámite para estudiante: {}, creando nuevo trámite", codigoRude);
            // Crear nuevo trámite si no existe
            TramiteEntity nuevoTramite = new TramiteEntity();
            nuevoTramite.setCodigoRude(codigoRude);
            nuevoTramite.setEstado(nuevoEstado.getCodigo());
            nuevoTramite.setFechaRegistro(LocalDate.now());
            nuevoTramite.setFechaModificacion(LocalDate.now());
            nuevoTramite.setUsuarioRegistro(usuarioModificacion);
            nuevoTramite.setUsuarioModificacion(usuarioModificacion);
            tramiteRepository.save(nuevoTramite);
        } else {
            TramiteEntity tramite = tramiteOpt.get();
            String estadoAnterior = tramite.getEstado();

            tramite.setEstado(nuevoEstado.getCodigo());
            tramite.setFechaModificacion(LocalDate.now());
            tramite.setUsuarioModificacion(usuarioModificacion);
            tramiteRepository.save(tramite);

            log.debug("Estado de trámite actualizado para {}: {} -> {}",
                    codigoRude, estadoAnterior, nuevoEstado.getCodigo());
        }
    }
}
