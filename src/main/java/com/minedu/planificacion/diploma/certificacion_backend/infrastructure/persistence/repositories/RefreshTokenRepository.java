package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.RefreshTokenEntity;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, String> {

    @Query("SELECT rt FROM RefreshTokenEntity rt WHERE rt.expires_at > :now AND rt.is_revoked = false")
    List<RefreshTokenEntity> findValidTokens(Instant now);

    @Modifying // modifica datos (DELETE)
    @Query("DELETE FROM RefreshTokenEntity rt WHERE rt.expires_at < :now")
    void deleteExpiredTokens(Instant now);

}
