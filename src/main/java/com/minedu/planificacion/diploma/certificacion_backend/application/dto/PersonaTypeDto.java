package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonaTypeDto {

    private String id;
    private Timestamp fechaCreacion;

    private String nombres;
    private String primerApellido;
    private String segundoApellido;
    private String tipoDocumento;
    private String nroDocumento;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaNacimiento;

    @Column(name = "uuid_ciudadano", columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID uuid_ciudadano;

}
