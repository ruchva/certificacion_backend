package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.Data;

@Data
public class ObtenerEstadisticasTecnicoLegalizacionDto {
    private Long totalEstudiantesInscritos;
    private Long totalFotografia;
    private Long totalDeclaracionJurada;
    private Long totalDeclaracionJuradaDirectores;
    private Long totalCorrecciones;
    private Long totalRevision;
    private Long totalGeneracion;
    private Long totalEntrega;
}
