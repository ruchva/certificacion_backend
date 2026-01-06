package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticasTecnicoLegalizacionModel {
    private Long totalEstudiantes;
    private Long totalFotografias;
    private Long totalDeclaracionJurada;
    private Long totalDeclaracionJuradaDirector;
    private Long totalCorrecciones;
    private Long totalRevision;
    private Long totalGeneracion;
    private Long totalEntrega;
}
