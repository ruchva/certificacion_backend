package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnidadEducativaAvanceDto {
    private int idUnidadEducativa;
    private String nombreUnidadEducativa;
    private int codSieUe;
    private Long totalEstudiantes;
    private Long enviadosJefeLegalizaciones;
    private Long observados;
    private Long rezagados;
}
