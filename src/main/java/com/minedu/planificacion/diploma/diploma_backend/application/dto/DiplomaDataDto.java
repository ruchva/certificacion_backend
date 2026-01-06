package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.sql.Date;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiplomaDataDto {

    //private String serieTipo;
    private String serieNumero;
    private String departamento;
    private String especialidad;
    private String nombreCompleto;
    private String lugarNacimiento;
    private Date fechaNacimiento;
    private String ciudadEmision;

}
