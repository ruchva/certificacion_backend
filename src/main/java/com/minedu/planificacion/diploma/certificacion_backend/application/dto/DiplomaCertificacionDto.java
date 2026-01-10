package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import java.sql.Date;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiplomaCertificacionDto {

    private Integer gestion;
    private String rude;
    private String cedulaIdentidad;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String nombres;
    private Date fechaNacimiento;
    private String departamento;
    private String provincia;
    private String localidad;
    private Boolean contrastado;
    private String codigoCertificacion;

}
