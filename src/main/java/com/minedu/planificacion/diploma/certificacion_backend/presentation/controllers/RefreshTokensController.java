package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.certificacion_backend.application.dto.AuthResponseDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.TokenDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.services.RefreshTokenService;
import com.minedu.planificacion.diploma.certificacion_backend.application.services.impl.TokenRefreshResponseImpl;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.RefreshTokenRepository;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/token")
@RequiredArgsConstructor
public class RefreshTokensController {

    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenService refreshTokenService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto refreshToken(@RequestBody TokenDto request, HttpServletResponse response,
            @CookieValue(name = "jid", required = false) String refreshTokenId) {

        TokenRefreshResponseImpl newToken = refreshTokenService.createAccessToken(request);
        if (newToken == null) {
            return AuthResponseDto.builder()
                    .finalizado(false)
                    .mensaje("Token de actualización inválido")
                    .build();
        }

        if (newToken.getNewRefreshTokenId() != null) {
            Cookie cookie = new Cookie("${refresh.token.name}", newToken.getNewRefreshTokenId());
            cookie.setHttpOnly(true); // para que la cookie no sea accesible por JavaScript
            // cookie.setSecure(true); // Solo si HTTPS
            cookie.setPath("/");
            cookie.setMaxAge(5 * 24 * 60 * 60); // 5 days
            response.addCookie(cookie);
        }

        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Token de acceso renovado con éxito.")
                .datos(Map.of("accessToken", newToken))
                .build();
    }

    @SuppressWarnings("null")
    @DeleteMapping("/{id}")
    public String eliminarRefreshToken(@PathVariable String id) {
        refreshTokenRepository.deleteById(id);
        return id;
    }
}
