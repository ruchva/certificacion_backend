package com.minedu.planificacion.diploma.diploma_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@OpenAPIDefinition(
    info = @Info(
        title = "Backend Diploma",
        version = "1.0",
        description = "Documentación de API para generación de diplomas"),
        security = {
            @SecurityRequirement(name = "bearerAuth")
        }
)
@SecurityScheme(
    name = "bearerAuth",
    scheme = "bearer",
    bearerFormat = "JWT",
    type = SecuritySchemeType.HTTP,
    in = SecuritySchemeIn.HEADER
)

@SpringBootApplication
@EnableConfigurationProperties
@EnableScheduling
public class DiplomaBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiplomaBackendApplication.class, args);
    }
}
