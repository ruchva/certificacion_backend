package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifySoftkeyPinRequest {
    @NotBlank(message = "El PIN es obligatorio")
    private String pin;
}
