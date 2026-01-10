package com.minedu.planificacion.diploma.certificacion_backend.application.services;

import com.minedu.planificacion.diploma.certificacion_backend.application.dto.AuthResponseDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.CambioRolRequestDto;

public interface AuthService {
    AuthResponseDto cambiarRol(String username, CambioRolRequestDto cambioRolRequest);
}