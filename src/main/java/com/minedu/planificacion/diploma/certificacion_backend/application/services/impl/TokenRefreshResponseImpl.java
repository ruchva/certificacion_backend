package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.util.Map;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TokenRefreshResponseImpl {

    private Map<String, Object> accessTokenData;
    private String newRefreshTokenId;

    public TokenRefreshResponseImpl(Map<String, Object> accessTokenData, String newRefreshTokenId) {
        this.accessTokenData = accessTokenData;
        this.newRefreshTokenId = newRefreshTokenId;
    }

}
