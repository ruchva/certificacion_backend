package com.minedu.planificacion.diploma.diploma_backend.application.services;

import java.util.Optional;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.TokenDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.impl.TokenRefreshResponseImpl;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.RefreshTokenEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.UsuarioEntity;

public interface RefreshTokenService {

    RefreshTokenEntity crearRefreshToken(UsuarioEntity usuario);
    Optional<RefreshTokenEntity> verificarRefreshToken(String token);
    void revocarToken(String token);
    void eliminarTokensVencidos();
    TokenRefreshResponseImpl createAccessToken(TokenDto datos);

}
