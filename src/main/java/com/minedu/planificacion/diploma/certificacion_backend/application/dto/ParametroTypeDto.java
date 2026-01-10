package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParametroTypeDto {

    private String id;
    private String codigo;
    private String nombre;
    private String grupo;
    private String descripcion;
    private String estado;

}
