package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.certificacion_backend.application.dto.TokenDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.services.RefreshTokenService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.exceptions.TokenRefreshException;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.RefreshTokenEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.UsuarioEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.UsuarioRolEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.RefreshTokenRepository;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.UsuarioRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private static final Logger logger = LoggerFactory.getLogger(RefreshTokenServiceImpl.class);
    private final RefreshTokenRepository refreshTokenRepository;
    private final UsuarioRepository usuarioRepository;
    private final JwtServiceImpl jwtUtil;

    @Value("${jwt.access.expiration}")
    private long accessTokenExpiration; // 1 hour
    @Value("${jwt.refresh.expiration}")
    private long refreshTokenExpiration; // 1 day

    @SuppressWarnings("static-access")
    @Override
    public RefreshTokenEntity crearRefreshToken(UsuarioEntity usuario) {
        // .1 add new RefreshToken field
        RefreshTokenEntity refreshToken = new RefreshTokenEntity();
        refreshToken.setGrant_id(usuario.getId().toString(0));
        refreshToken.setIat(Instant.now());
        refreshToken.setExpires_at(Instant.now().plusMillis(86400000)); // 1 día
        refreshToken.setIs_revoked(false);
        return refreshTokenRepository.save(refreshToken);
    }

    @SuppressWarnings("null")
    public RefreshTokenEntity create(String grantID) {
        // .1 add new RefreshToken field from rotation process
        RefreshTokenEntity refreshToken = RefreshTokenEntity.create(grantID, accessTokenExpiration);
        return refreshTokenRepository.save(refreshToken);
    }

    @SuppressWarnings("null")
    @Transactional
    public TokenRefreshResponseImpl createAccessToken(TokenDto datos) {
        logger.info("Iniciando proceso de creación de access token con refresh token {}", datos.getAccessToken());
        // .1
        RefreshTokenEntity refreshToken = refreshTokenRepository.findById(datos.getAccessTokenId())
                .orElseThrow(() -> new TokenRefreshException(datos.getAccessTokenId(),
                        "Refresh token no se encuentra en la base de datos."));
        // .2
        if (refreshToken.getIs_revoked() || refreshToken.getExpires_at().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken); // Limpiar token inválido
            throw new TokenRefreshException(datos.getAccessTokenId(),
                    "¡El token de refresco ha expirado o ha sido revocado! Por favor, inicie sesión de nuevo.");
        }
        // .3
        UsuarioEntity usuario = usuarioRepository.findById(Long.valueOf(refreshToken.getGrant_id()))
                .orElseThrow(() -> new RuntimeException(
                        "Inconsistencia de datos: Usuario asociado al token no encontrado. ID: "
                                + refreshToken.getGrant_id()));
        // .4
        Long idRolAnterior = jwtUtil.extractClaim(datos.getAccessToken(), claims -> claims.get("idRol", Long.class));
        UsuarioRolEntity rolActual = usuario.getUsuarioRoles().stream()
                .filter(rol -> rol.getId().equals(idRolAnterior))
                .findFirst()
                .orElseThrow(() -> new TokenRefreshException("Rol no encontrado"));
        // new payload a partir del anterior token //DEBIL pero funcional
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", usuario.getId().toString());
        claims.put("roles", usuario.getUsuarioRoles());
        claims.put("idRol", rolActual.getRol().getId().toString());
        claims.put("rol", rolActual.getRol().getRol());
        String username = jwtUtil.extraeUsername(datos.getAccessToken());
        String newAccessToken = jwtUtil.generateToken(claims, username,
                new Date(System.currentTimeMillis() + 1000 * 60 * 24)); // +24 horas
        // datos de respuesta
        Map<String, Object> responseData = Map.of(
                "accessToken", newAccessToken,
                "refreshToken", refreshToken.getId(),
                "expiresIn", accessTokenExpiration);
        // Rotation refresh token
        Duration timeUntilExpiry = Duration.between(Instant.now(), refreshToken.getExpires_at());
        String newRefreshTokenId = null;
        if (timeUntilExpiry.toMillis() < refreshTokenExpiration) {
            logger.info("Rotando refresh token para el usuario: {}", usuario.getId());
            refreshTokenRepository.delete(refreshToken); // Invalida el anterior
            RefreshTokenEntity newRefreshToken = create(refreshToken.getGrant_id());
            newRefreshTokenId = newRefreshToken.getId();
        }
        return new TokenRefreshResponseImpl(responseData, newRefreshTokenId);
    }

    @SuppressWarnings("null")
    @Override
    public Optional<RefreshTokenEntity> verificarRefreshToken(String refreshTokenId) {
        return refreshTokenRepository.findById(refreshTokenId);
    }

    @SuppressWarnings("null")
    @Override
    public void revocarToken(String refreshTokenId) {
        refreshTokenRepository.findById(refreshTokenId).ifPresent(refreshToken -> {
            refreshToken.setIs_revoked(true);
            refreshTokenRepository.save(refreshToken);
        });
    }

    @Override
    public void eliminarTokensVencidos() {
        refreshTokenRepository.deleteExpiredTokens((Instant.now()));
    }

    @Scheduled(cron = "${app.scheduling.delete-expired-tokens.cron}")
    @Transactional
    public void eliminarCaducos() {
        logger.info("Ejecutando tarea programada: eliminando refresh tokens caducos.");
        refreshTokenRepository.deleteExpiredTokens(Instant.now());
        logger.info("Tarea de limpieza de tokens finalizada.");
    }

}
