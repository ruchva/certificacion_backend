package com.minedu.planificacion.diploma.certificacion_backend.presentation.requests;

import java.util.UUID;

import lombok.Data;

@Data
public class CantidadRequest {
    private UUID idServicio;
    private Integer idPrecio;
    private Integer idNacionalidadTipo;
}
