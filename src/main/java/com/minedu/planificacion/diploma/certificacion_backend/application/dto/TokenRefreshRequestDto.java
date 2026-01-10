package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenRefreshRequestDto {
    @NotBlank(message = "El refresh token no puede estar vacío")
    private String refreshToken;
}
