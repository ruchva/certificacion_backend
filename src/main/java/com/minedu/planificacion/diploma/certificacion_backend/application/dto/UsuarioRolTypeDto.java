package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioRolTypeDto {

    private String estado;
    private String transaccion;
    private String usuarioCreacion;
    private Timestamp fechaCreacion;
    private String usuarioModificacion;
    private Timestamp fechaModificacion;

    private String id;
    private String idRol;
    private String idUsuario;
    private RolTypeDto rol;

}
