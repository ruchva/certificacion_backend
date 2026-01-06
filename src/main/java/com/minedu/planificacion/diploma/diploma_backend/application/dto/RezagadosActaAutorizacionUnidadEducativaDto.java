package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RezagadosActaAutorizacionUnidadEducativaDto {
    private Integer codigoRue;
    private String nombreUnidadEducativa;
    private List<RezagadosActaAutorizacionEstudianteDto> estudiantes;
}
