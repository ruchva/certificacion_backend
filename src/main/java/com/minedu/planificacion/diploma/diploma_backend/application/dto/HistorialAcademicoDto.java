package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistorialAcademicoDto {
    private String codigoRude;
    private String distritoEducativo;
    private String unidadEducativa;
    private int codigoSie;
    private String escolaridad;
    private String estadomatricula;
    private int gestion;
}
