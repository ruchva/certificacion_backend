package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "refresh_tokens", schema = "usuarios")
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class RefreshTokenEntity {

    @Id
    private String id;

    private String grant_id;// usuario
    private Instant iat;// fecha creacion
    private Instant expires_at;// fecha expiracion
    private Boolean is_revoked = false;// revocado si/no

    @JdbcTypeCode(SqlTypes.JSON)
    private JsonNode data;

    public static RefreshTokenEntity create(String grantId, Long ttlMillis) {
        RefreshTokenEntity token = new RefreshTokenEntity();
        token.setId(UUID.randomUUID().toString());
        token.setGrant_id(grantId);
        token.setIat(Instant.now());
        token.setExpires_at(Instant.now().plusMillis(ttlMillis));
        token.setIs_revoked(false);
        return token;
    }

}
