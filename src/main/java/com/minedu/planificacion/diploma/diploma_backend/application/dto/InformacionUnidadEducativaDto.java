package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class InformacionUnidadEducativaDto {
    private int codigoRue;
    private String nombre;
    private int idDistrito;
    private String distrito;
    private int idDepartamento;
    private String departamento;
}
