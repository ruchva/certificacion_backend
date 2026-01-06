package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticasJefeLegalizacionModel {
    private Integer totalEstudiantes;
    private Integer totalFotografias;
    private Integer totalDeclaracionJurada;
    private Integer totalDeclaracionJuradaDirector;
    private Integer totalCorrecciones;
    private Integer totalRevision;
    private Integer totalGeneracion;
    private Integer totalEntrega;
}
