package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import lombok.Data;

@Data
public class AuthRequestDto {
    private String usuario;
    private String contrasena;
}
