package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.List;

import lombok.Data;

@Data
public class PersonasDto {
    private Long id;
    private String nombres;
    private String primerApellido;
    private String segundoApellido;
    private String departamento;
    private String distrito;
    private List<UnidadEducativaParaleloDto> unidadesEducativas;
}
