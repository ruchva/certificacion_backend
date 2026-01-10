package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.certificacion_backend.application.dto.AuthRequestDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.AuthResponseDto;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthenticationController {

    private static final String MENSAJE_USAR_FILTRO_JWT = "Usar el filtro JwtAuthenticationFilter";

    @PostMapping("/auth")
    @Operation(summary = "Autenticar usuario", description = "Procesado por JwtAuthenticationFilter")
    public AuthResponseDto auth(@RequestBody AuthRequestDto authRequest) {
        throw new UnsupportedOperationException(MENSAJE_USAR_FILTRO_JWT);
    }
}
