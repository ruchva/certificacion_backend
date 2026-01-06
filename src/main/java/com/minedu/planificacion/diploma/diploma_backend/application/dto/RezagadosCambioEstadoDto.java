package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class RezagadosCambioEstadoDto {
    private String codigoRude;
    private String estado;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fechaModificacion;
    private Boolean esRezagado;
}
