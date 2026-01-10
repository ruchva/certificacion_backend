package com.minedu.planificacion.diploma.certificacion_backend.domain.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class TokenRefreshException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TokenRefreshException(String token, String message) {
        super(String.format("Falló para el token [%s]: %s", token, message));
    }

    public TokenRefreshException(String message) {
        super(message);
    }
}