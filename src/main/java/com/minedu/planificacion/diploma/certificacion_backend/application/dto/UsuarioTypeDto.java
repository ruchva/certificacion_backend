package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import java.sql.Timestamp;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioTypeDto {

    private String id;
    private Timestamp fechaCreacion;

    private String usuario;
    private String estado;
    private String contrasena;
    private String correoElectronico;
    private boolean ciudadaniaDigital;
    private String usuarioCreacion;

    private List<UsuarioRolTypeDto> usuarioRol;
    private PersonaTypeDto persona;

}
