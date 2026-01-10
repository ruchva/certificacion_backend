package com.minedu.planificacion.diploma.certificacion_backend.domain.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioPersonaModel {
    private Long idUsuario;
    private Long idPersona;
    private String usuario;
    private String rol;
    private String rolNombre;
    private String nombres;
    private String primerApellido;
    private String segundoApellido;
    private Long idDepartamento;
    private Long idDistrito;
    private String nombreDepartamento;
    private String nombreDistrito;
}
