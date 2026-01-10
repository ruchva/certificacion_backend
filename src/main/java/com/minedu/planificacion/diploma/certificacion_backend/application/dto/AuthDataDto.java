package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import java.util.List;

//import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthDataDto {

    private String access_token;
    private String id;
    private String usuario;
    private boolean ciudadaniaDigital;
    private String correoElectronico;
    private String urlFoto;
    private String estado;
    private boolean tieneFirmaDigital;
    private List<?> roles;
    private String idRol;
    private String rol;
    private PersonaTypeDto persona;
    private int idDepartamento;
    private int idDistrito;
}
