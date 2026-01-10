package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.security;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.security.Keys;

@Component
public class TokenJwtConfig {

    // Configuración de JWT para la aplicación
    public static final long EXPIRATION_TIME = 86400000; // 24 horas
    public static final String CONTENT_TYPE = "application/json";
    public static final String PREFIX_TOKEN = "Bearer ";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static SecretKey SECRET_KEY;

    public TokenJwtConfig(@Value("${jwt.secret}") String secret) {
        SECRET_KEY = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
