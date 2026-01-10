package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;

@Data
public class ServiciosDto {
    private UUID idServicio;
    private Long idNumeroServicio;
    private String numeroServicio;
    private String nombreServicio;
    private String descripcion;
    private Boolean estadoServicio;
    private LocalDateTime fechaCreacion;
}
