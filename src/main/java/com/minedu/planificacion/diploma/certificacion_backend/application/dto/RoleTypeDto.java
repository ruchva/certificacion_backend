package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleTypeDto {

    private String idRol;
    private String rol;
    private String nombre;
    private String descripcion;
    private List<?> modulos;

}
