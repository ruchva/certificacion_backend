package com.minedu.planificacion.diploma.certificacion_backend.domain.models;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class PreciosModel {
    private Long idPrecio;
    private String nombrePrecio;
    private BigDecimal precio;
    private String moneda;
    private String monedaAbreviatura;
    private String descripcion;
    private Boolean estado;
}
