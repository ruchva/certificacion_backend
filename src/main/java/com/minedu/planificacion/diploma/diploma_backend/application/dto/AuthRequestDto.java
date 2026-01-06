package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.Data;

@Data
public class AuthRequestDto {
    private String usuario;
    private String contrasena;
}
