package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.Data;

@Data
public class EstadisticasCacheDto {
    private int idEstadisticasCache;
    private String tipo;
    private Long identificador;
    private String datos;
}
