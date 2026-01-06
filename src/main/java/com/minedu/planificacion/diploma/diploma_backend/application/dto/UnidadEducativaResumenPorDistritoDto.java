package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnidadEducativaResumenPorDistritoDto {
    private Integer codigoSieUe;
    private String unidadEducativa;
    private Integer totalRezagados;
    private Integer totalObservados;
    private Integer totalPendientes;
    private Integer totalEstudiantes;

    private Integer totalRegistros;

    private Integer totalGenerados;
    private Integer totalFirmados;
}
