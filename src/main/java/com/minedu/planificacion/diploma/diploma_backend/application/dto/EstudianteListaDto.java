package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para listar estudiantes en paralelos
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstudianteListaDto {

    private Integer idEstudiante;
    private String codSieUe;
    private String codigoRude;
    private String apPaterno;
    private String apMaterno;
    private String nombre;
    private String fechaNacimiento;
    private String genero;
    private String ci;
    private String ciComplemento;
    private String dni;
    private Integer idUnidadEducativa;
    private String paralelo;
    private String estadoMatricula;

    private String archivoFotoDigital;
    private Boolean archivoFotoDigitalEstado;

    private String archivoDeclaracionJurada;
    private Boolean archivoDeclaracionJuradaEstado;

    private String archivoDeclaracionJuradaFirmada;
    private Boolean archivoDeclaracionJuradaFirmadaEstado;
}
