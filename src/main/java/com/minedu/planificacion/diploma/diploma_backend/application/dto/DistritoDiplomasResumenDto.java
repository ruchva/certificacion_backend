package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class DistritoDiplomasResumenDto {
    Long id;
    String nombre;
    Integer totalDiplomas;
    Integer firmadosDiplomas;
}
