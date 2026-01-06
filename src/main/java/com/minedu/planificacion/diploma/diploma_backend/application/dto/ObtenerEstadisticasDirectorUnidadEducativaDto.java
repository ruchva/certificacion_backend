package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.Data;

@Data
public class ObtenerEstadisticasDirectorUnidadEducativaDto {
    private Long totalEstudiantesInscritos;
    private Long totalEstudiantesCompletos;
    private Long totalEstudiantesPendientes;
    private Long totalEstudiantesObservados;
    private Long totalCorrecciones;
    private Long totalGeneracion;
    private Long totalRevision;
    private Long totalDerivados;
}
