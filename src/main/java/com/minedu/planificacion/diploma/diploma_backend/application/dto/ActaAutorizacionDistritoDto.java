package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActaAutorizacionDistritoDto {
    private String nombreDepartamento;
    private String siglaDepartamento;
    private String nombreDistrito;
    private List<ActaAutorizacionUnidadEducativaDto> unidadesEducativas;
}
