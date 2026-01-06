package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import com.github.javafaker.Bool;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstudiantesDiplomaDocumentoDto {
    private String codigoRude;
    private Long codUeId;
    private Long codigoRue;
    private String nombreUnidadEducativa;
    private String apPaterno;
    private String apMaterno;
    private String nombre;
    private String fechaNacimiento;
    private String genero;
    private Boolean emparejaSereci;
    private String cedula;
    private Long expedidoId;
    private Long dni;
    private String paralelo;
    private String estadoMatricula;
    private String estadoProceso;
    private String provincia;
    private String localidad;
    private String pais;
    private String nombreDepartamento;
    private Long codigoDepartamento;
    private String nombreDistrito;
    private Long codigoDistrito;
    private Boolean archivoFotoDigitalEstado;
    private String archivoFotoDigital;
    private Boolean archivoDeclaracionJuradaEstado;
    private String archivoDeclaracionJurada;
    private Boolean archivoDeclaracionJuradaFirmadaEstado;
    private String archivoDeclaracionJuradaFirmada;
    private Long idTramite;
    private String estadoTramite;
    private Boolean esRezagado;
    private Integer gestion;
    private String nombreDepartamentoUe;
}
