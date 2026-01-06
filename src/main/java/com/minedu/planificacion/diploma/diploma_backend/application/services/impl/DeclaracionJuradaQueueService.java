package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaEstudianteDto;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Servicio encargado de encolar trabajos de generación de declaraciones juradas.
 * Centraliza la interacción con la cola Redis para mantener la lógica desacoplada.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeclaracionJuradaQueueService {

    private final UnidadEducativaEstudianteQueryService unidadEducativaEstudianteQueryService;
    private final RedisJobQueueImpl redisJobQueue;

    public int encolarTrabajosDeclaracionJuradaPorColegio(int codigoRue) {
        UnidadEducativaEstudianteDto estudiantes = unidadEducativaEstudianteQueryService
                .obtenerEstudiantesPorCodigoRue(codigoRue);
        if (estudiantes == null || estudiantes.getEstudiantes() == null || estudiantes.getEstudiantes().isEmpty()) {
            log.warn("No se encontraron estudiantes para el colegio con RUE: {}", codigoRue);
            return 0;
        }

        Map<String, Object> payload = Map.of("estudiantes", estudiantes);
        String jobId = redisJobQueue.enqueueJob("declaracionJurada", payload);

        log.debug("Trabajo encolado correctamente para el colegio RUE {} (Job ID: {}) con {} estudiantes",
                codigoRue, jobId, estudiantes.getEstudiantes().size());

        return estudiantes.getEstudiantes().size();
    }
}
