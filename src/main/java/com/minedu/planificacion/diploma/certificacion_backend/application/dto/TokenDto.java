package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenDto {

    private String accessToken;// old token
    private String refreshToken;// new token, null si no se renueva
    private String accessTokenId;// id del old token

}
