package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/*
 * DTO para la información de un estudiante
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstudianteDtoImpl {
    private int idEstudiante;
    private String codSieUe;
    private String codigoRude;
    private String apPaterno;
    private String apMaterno;
    private String nombre;
    private Date fechaNacimiento;
    private String genero;
    private String ci;
    private String ciComplemento;
    private String dni;
    private Integer codigoRue;
    private String paralelo;
    private String estadoMatricula;

    private String archivoFotoDigital;
    private String archivoFotoDigitalEstado;
    private String archivoDeclaracionJurada;
    private String archivoDeclaracionJuradaEstado;
    private Integer tramite;
}
