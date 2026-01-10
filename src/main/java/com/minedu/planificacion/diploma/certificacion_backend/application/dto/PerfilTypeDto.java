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
public class PerfilTypeDto {

    private String id;
    private String usuario;
    private boolean ciudadaniaDigital;
    private String correoElectronico;
    private String urlFoto;
    private String estado;
    private boolean tieneFirmaDigital;
    private List<?> roles;
    private PersonaTypeDto persona;
    private String idRol;
    private int idDepartamento;
    private int idDistrito;
}
