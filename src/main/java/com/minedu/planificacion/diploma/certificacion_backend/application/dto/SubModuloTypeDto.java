package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SubModuloTypeDto {

    private String estado;
    private Long id;
    private String label;
    private String url;
    private String nombre;
    private PropiedadesModuloDto propiedades;

    public SubModuloTypeDto(Long id, String estado, String label, String url, String nombre,
            PropiedadesModuloDto propiedades) {
        this.id = id;
        this.estado = estado;
        this.label = label;
        this.url = url;
        this.nombre = nombre;
        this.propiedades = propiedades;
    }

}
