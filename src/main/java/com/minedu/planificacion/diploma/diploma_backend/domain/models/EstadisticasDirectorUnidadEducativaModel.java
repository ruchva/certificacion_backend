package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticasDirectorUnidadEducativaModel {
    private Long totalEstudiantes;
    private Long totalRequisitosCompletos;
    private Long totalRequisitosPendientes;
    private Long totalObservados;
    private Long totalCorrecciones;// getTotalCorrecciones
    private Long totalDerivados;
    private Long totalRevision;
    private Long totalGeneracion;
}
