package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.List;

import lombok.Data;

@Data
public class UnidadEducativaEstudianteDto {
    private String departamento;
    private int idDistrito;
    private Integer codigoRue;
    private List<InformacionEstudianteDto> estudiantes;
}


