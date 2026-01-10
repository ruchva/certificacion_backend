package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.security;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public abstract class GrantedAuthorityJsonCreator {

    // This class is used to create a JSON representation of GrantedAuthority
    // It is necessary for deserializing the GrantedAuthority from JSON
    // when using Spring Security with JWT tokens.
    // The @JsonCreator annotation indicates that this constructor should be used
    // when deserializing a GrantedAuthority object from JSON.
    @JsonCreator
    public GrantedAuthorityJsonCreator(@JsonProperty("authority") String role) {
    }

}
