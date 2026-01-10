package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModulosTodosTypeDto {

    private String estado;
    private Timestamp fechaCreacion;
    private String id;
    private String label;
    private String url;
    private String nombre;
    private PropiedadesModuloDto propiedades;
    private ModuloPadreDto modulo;

}
