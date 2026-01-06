package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.Data;

@Data
public class BandejaReglaViewDto {
    private Long id;
    private String codigoRol;
    private String bandejaCodigo;
    private String estadoCodigo;
    private String filtroEstadoMatricula;
}
