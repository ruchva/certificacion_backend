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
public class UsuarioCiudadaniaDto {

    private String usuario;
    private String estado;
    private List<UsuarioRolTypeDto> roles;
    private boolean ciudadania;
    private String usuarioCreacion;

}
