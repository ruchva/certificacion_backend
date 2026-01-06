package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UnidadEducativaParaleloDto {
    private int codigoRue;
    private String nombre;
    private String direccion;
    private int idDistrito;
    private List<String> paralelos = new ArrayList<>();
}
