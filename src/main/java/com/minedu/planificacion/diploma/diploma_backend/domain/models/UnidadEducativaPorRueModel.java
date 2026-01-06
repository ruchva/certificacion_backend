package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UnidadEducativaPorRueModel {
    private Integer rue;
    private String nombre;
    private String direccion;
    private String director;
    private String nombreDepartamento;
}
