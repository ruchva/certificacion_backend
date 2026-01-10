package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDto {
    private boolean finalizado;
    private String mensaje;
    private Object datos;
    private String status;
}
