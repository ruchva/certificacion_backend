package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnidadEducativaEstadisticaDto {
    long estudiantesInscritos;
    long totalEstudiantesRequisitosCompletos;
    long totalEstudiantesRequisitosPendientes;
    long totalEstudiantesObservados;
    long totalTramitesAprobados;
}
