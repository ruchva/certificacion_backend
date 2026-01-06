package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minedu.planificacion.diploma.diploma_backend.application.services.TramiteEstadoService;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.EstadoTramiteEnum;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.TipoImagenEnum;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.EstudianteDocumentoEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.TramiteEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.TramiteObservacionEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.EstudiantesRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.ObservacionesCustomRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.TramiteObservacionRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.TramiteRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TramiteEstadoServiceImpl implements TramiteEstadoService {

    private final TramiteRepository tramiteRepository;
    private final EstudiantesRepository estudiantesRepository;
    private final TramiteObservacionRepository tramiteObservacionRepository;
    private final ObservacionesCustomRepository observacionesCustomRepository;

    @Override
    @Transactional
    public void actualizarEstadoPorDocumento(String codigoRude, TipoImagenEnum tipoDocumento) {
        log.info("Actualizando estado del trámite para estudiante: {} por documento: {}",
                codigoRude, tipoDocumento.getValor());

        Optional<TramiteEntity> tramiteOpt = tramiteRepository.findByCodigoRude(codigoRude);
        if (tramiteOpt.isEmpty()) {
            log.warn("No se encontró trámite para el estudiante: {}", codigoRude);
            return;
        }

        TramiteEntity tramite = tramiteOpt.get();
        String estadoAnterior = tramite.getEstado();
        log.info("Estado anterior del trámite para estudiante {}: {}", codigoRude, estadoAnterior);

        switch (tipoDocumento) {
            case FOTOGRAFIA:
                if (EstadoTramiteEnum.POR_COMPLETAR.getCodigo().equals(estadoAnterior)) {
                    // Verificar si ya tiene declaración jurada y completa tramite del director
                    if (tieneDocumentosCompletos(codigoRude)) {
                        cambiarEstado(tramite, EstadoTramiteEnum.COMPLETO, codigoRude);
                    } else {
                        // Mantener en Por Completar hasta que tenga los documentos completos foto y declaracion jurada firmada
                        log.info("Foto subida para estudiante: {} - mantiene estado {} hasta completar documentos",
                                codigoRude, EstadoTramiteEnum.POR_COMPLETAR.getDescripcion());
                        tramite.setFechaModificacion(LocalDate.now());
                        tramite.setUsuarioModificacion("SISTEMA");
                    }
                } else {
                    // Si ya tiene otro estado, verificar si ahora está completo
                    verificarDocumentosCompletos(codigoRude, tramite);
                }
                break;

            case DECLARACION_JURADA_FIRMADA:
                // Verificar completitud después de subir declaración firmada
                verificarDocumentosCompletos(codigoRude, tramite);
                break;

            case DECLARACION_JURADA:
                if (EstadoTramiteEnum.POR_COMPLETAR.getCodigo().equals(estadoAnterior)) {
                    cambiarEstado(tramite, EstadoTramiteEnum.POR_COMPLETAR, codigoRude);
                }
                break;
            default:
                throw new IllegalArgumentException("Tipo de documento no soportado: " + tipoDocumento);
        }

        tramiteRepository.save(tramite);
        log.info("Trámite actualizado y guardado para estudiante: {}", codigoRude);
    }


    /**
     * Cambia el estado del trámite
     */
    private void cambiarEstado(TramiteEntity tramite, EstadoTramiteEnum nuevoEstado, String codigoRude) {
        String estadoAnterior = tramite.getEstado();

        tramite.setEstado(nuevoEstado.getCodigo());
        tramite.setFechaModificacion(LocalDate.now());
        tramite.setUsuarioModificacion("SISTEMA");

        log.info("Estado cambiado de {} a {} ({}) para estudiante: {}",
                estadoAnterior,
                nuevoEstado.getCodigo(),
                nuevoEstado.getDescripcion(),
                codigoRude);
    }

    private void verificarDocumentosCompletos(String codigoRude, TramiteEntity tramite) {
        if (tieneDocumentosCompletos(codigoRude)) {
            cambiarEstado(tramite, EstadoTramiteEnum.COMPLETO, codigoRude);
        }
    }

    @Override
    public boolean tieneDocumentosCompletos(String codigoRude) {
        // Verificar si tiene foto Y declaración jurada firmada
        EstudianteDocumentoEntity foto = estudiantesRepository
            .findDocumentoPorTipo(codigoRude, TipoImagenEnum.FOTOGRAFIA.getValor());
        EstudianteDocumentoEntity declaracionFirmada = estudiantesRepository
            .findDocumentoPorTipo(codigoRude, TipoImagenEnum.DECLARACION_JURADA_FIRMADA.getValor());

        boolean tieneFoto = foto != null && "ACTIVO".equals(foto.getEstado());
        boolean tieneDeclaracionFirmada = declaracionFirmada != null && "ACTIVO".equals(declaracionFirmada.getEstado());

        log.debug("Verificación documentos para estudiante {}: Foto={}, Declaración Firmada={}",
                codigoRude, tieneFoto, tieneDeclaracionFirmada);

        return tieneFoto && tieneDeclaracionFirmada;
    }

    @Override
    public boolean puedeDerivarse(String codigoRude) {
        Optional<TramiteEntity> tramiteOpt = tramiteRepository.findByCodigoRude(codigoRude);
        if (tramiteOpt.isEmpty()) {
            return false;
        }

        TramiteEntity tramite = tramiteOpt.get();
        EstadoTramiteEnum estadoActual = EstadoTramiteEnum.fromCodigo(tramite.getEstado());

        boolean puedeDerivarse = estadoActual != null &&
                                estadoActual.puedeDerivarse() &&
                                tieneDocumentosCompletos(codigoRude);

        log.debug("Estudiante {} puede derivarse: {} (Estado: {})", codigoRude, puedeDerivarse,
                estadoActual != null ? estadoActual.getDescripcion() : "Desconocido");
        return puedeDerivarse;
    }

    @Override
    @Transactional
    public void derivarADepartamental(String codigoRude, String usuarioDerivacion) {
        if (!puedeDerivarse(codigoRude)) {
            throw new IllegalStateException(
                "El estudiante " + codigoRude + " no cumple los requisitos para derivarse. " +
                "Debe tener estado 'Documentos Completados' y tener foto y declaración jurada firmada subidas."
            );
        }

        Optional<TramiteEntity> tramiteOpt = tramiteRepository.findByCodigoRude(codigoRude);
        if (tramiteOpt.isEmpty()) {
            throw new IllegalStateException("No se encontró trámite para el estudiante: " + codigoRude);
        }

        TramiteEntity tramite = tramiteOpt.get();
        EstadoTramiteEnum estadoAnterior = EstadoTramiteEnum.fromCodigo(tramite.getEstado());

        // Hito: enviado a Jefe de Legalizaciones (JL)
        cambiarEstado(tramite, EstadoTramiteEnum.ENVIADO_JEFE_LEGALIZACIONES, codigoRude);
        tramite.setUsuarioModificacion(usuarioDerivacion);

        tramiteRepository.save(tramite);

        log.info("Estudiante {} enviado a Jefe de Legalizaciones por usuario {}. Estado: {} -> {}",
                codigoRude, usuarioDerivacion,
                estadoAnterior != null ? estadoAnterior.getDescripcion() : "Desconocido",
                EstadoTramiteEnum.ENVIADO_JEFE_LEGALIZACIONES.getDescripcion());
    }

    @Override
    public String obtenerEstadoTramite(String codigoRude) {
        Optional<TramiteEntity> tramiteOpt = tramiteRepository.findByCodigoRude(codigoRude);
        return tramiteOpt.map(TramiteEntity::getEstado).orElse(null);
    }

    @Override
    @Transactional
    public void marcarComoObservado(String codigoRude, String tipoObservacion, int idObservacion, String usuarioModificacion) {
        Optional<TramiteEntity> tramiteOpt = tramiteRepository.findByCodigoRude(codigoRude);
        if (tramiteOpt.isEmpty()) {
            throw new IllegalStateException("No se encontró trámite para el estudiante: " + codigoRude);
        }

        TramiteEntity tramite = tramiteOpt.get();
        EstadoTramiteEnum estadoActual = EstadoTramiteEnum.fromCodigo(tramite.getEstado());
        if (estadoActual == null || !estadoActual.esBandejaTecnico()) {
            throw new IllegalStateException("El estudiante no está en estado para ser observado");
        }

        // Determinar el estado de observación según el tipo
        EstadoTramiteEnum nuevoEstado = "sie".equals(tipoObservacion)
            ? EstadoTramiteEnum.FALTAN_REQUISITOS
            : EstadoTramiteEnum.OBSERVADO_POR_DDE;

        tramite.setEstado(nuevoEstado.getCodigo());
        tramite.setObservacion(idObservacion);
        tramite.setFechaModificacion(LocalDate.now());
        tramite.setUsuarioModificacion(usuarioModificacion);

        tramiteRepository.save(tramite);

        TramiteObservacionEntity observacion = new TramiteObservacionEntity();
        observacion.setIdTramite(tramite.getIdTramite());
        observacion.setIdObservacion(idObservacion);
        observacion.setDescripcionAdicional("");
        observacion.setUsuarioRegistro(usuarioModificacion);
        tramiteObservacionRepository.save(observacion);

        log.info("Estudiante {} marcado como observado por usuario {}. Estado: {} -> {}",
                codigoRude, usuarioModificacion, estadoActual.getDescripcion(), nuevoEstado.getDescripcion());
    }

    @Override
    @Transactional
    public void marcarComoObservadoCustom(String codigoRude, String tipoObservacion, String observacionMensaje, String usuarioModificacion) {
        Optional<TramiteEntity> tramiteOpt = tramiteRepository.findByCodigoRude(codigoRude);
        if (tramiteOpt.isEmpty()) {
            throw new IllegalStateException("No se encontró trámite para el estudiante: " + codigoRude);
        }

        EstadoTramiteEnum nuevoEstado = "sie".equals(tipoObservacion)
            ? EstadoTramiteEnum.FALTAN_REQUISITOS
            : EstadoTramiteEnum.OBSERVADO_POR_DDE;

        TramiteEntity tramite = tramiteOpt.get();

        EstadoTramiteEnum estadoActual = EstadoTramiteEnum.fromCodigo(tramite.getEstado());
        if (estadoActual == null || !estadoActual.esBandejaTecnico()) {
            throw new IllegalStateException("El estudiante no está en estado para ser observado");
        }

        tramite.setEstado(nuevoEstado.getCodigo());
        tramite.setObservacion(null);
        tramite.setFechaModificacion(LocalDate.now());
        tramite.setUsuarioModificacion(usuarioModificacion);


        Long idObservacionesCustom = observacionesCustomRepository.insertObservacionesCustom(
            observacionMensaje,
            tipoObservacion
        );

        observacionesCustomRepository.insertTramiteObservaciones(
            tramite.getIdTramite(),
            null,
            null,
            LocalDateTime.now(),
            usuarioModificacion,
            true,
            idObservacionesCustom
        );

        // log.info("Estudiante {} marcado como observado por usuario {}. Estado: {} -> {}", codigoRude, usuarioModificacion, estadoActual.getDescripcion(), nuevoEstado.getDescripcion());
    }
}
