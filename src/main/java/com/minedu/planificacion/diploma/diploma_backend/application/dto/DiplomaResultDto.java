package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.Data;

@Data
public class DiplomaResultDto {

    private String serie;
    private String departamento;
    private String especialidad;
    private String nombreCompleto;
    private String lugarNacimiento;
    private String fechaNacimiento;
    private String ciudadEmision;
    private String diaEmision;
    private String mesAnioEmision;
    // private String codigoBarras1;//QR
    private String codigoBarras2;// Barras
    private String firma1;
    // private String firma2;
    private String cargo1;
    // private String cargo2;
    private String urlDiplomaGenerado;
    private String diplomaGenerado;
    private Long idTramite;
    private String codigoVerificacion;
    private String codigoRude;
    private Long idLote;
}
