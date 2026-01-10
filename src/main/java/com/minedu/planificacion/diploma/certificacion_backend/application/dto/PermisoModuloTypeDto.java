package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import java.util.List;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.ModuloEntity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PermisoModuloTypeDto {

    private String estado;
    private Long id;
    private String label;
    private String url;
    private String nombre;
    private PropiedadesModuloDto propiedades;
    private ModuloEntity modulo; // Referencia al módulo principal padre
    private List<SubModuloTypeDto> subModulo; // Lista de submódulos permitidos

    // Constructor para facilitar la creación de objetos filtrados
    public PermisoModuloTypeDto(ModuloEntity modulo, PropiedadesModuloDto propiedades,
            List<SubModuloTypeDto> subModulosFiltrados) {
        this.estado = modulo.getEstado().toString();
        this.id = modulo.getId();
        this.label = modulo.getLabel();
        this.url = modulo.getUrl();
        this.nombre = modulo.getNombre();
        this.propiedades = propiedades;
        this.modulo = modulo.getModulo(); // Mantiene la referencia al padre original si existe
        this.subModulo = subModulosFiltrados;
    }

}
