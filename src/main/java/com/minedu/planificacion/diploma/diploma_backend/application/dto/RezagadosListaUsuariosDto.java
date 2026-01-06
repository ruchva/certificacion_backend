package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RezagadosListaUsuariosDto {
    private Long idUsuario;
    private Long usuario;
    private Long idPersona;
    private String rolNombre;
    private String rol;
    private Integer idDepartamento;
    private Long idDistrito;
}
