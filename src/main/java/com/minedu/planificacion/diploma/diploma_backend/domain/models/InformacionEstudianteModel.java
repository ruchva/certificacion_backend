package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import java.util.List;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.HistorialAcademicoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObservacionDto;

import lombok.Data;

@Data
public class InformacionEstudianteModel {
    private String codigoRude;
    private String apPaterno;
    private String apMaterno;
    private String nombre;
    private String fechaNacimiento;
    private String genero;
    private String cedula;
    private String cedulaComplemento;
    private String dni;
    private String paralelo;
    private String estadoMatricula;
    private String archivoFotoDigital;
    private Boolean archivoFotoDigitalEstado;
    private String archivoDeclaracionJurada;
    private Boolean archivoDeclaracionJuradaEstado;
    private String archivoDeclaracionJuradaFirmada;
    private Boolean archivoDeclaracionJuradaFirmadaEstado;
    private Long codigoRue;
    private Long codUeId;
    private String nombreUnidadEducativa;
    private String nombreDepartamento;
    private Long codigoDepartamento;
    private String nombreDistrito;
    private Long codigoDistrito;
    private String nombreProvincia;
    private String nombreLocalidad;
    private String pais;
    private Boolean esObservado;
    private String lugarNacimiento;
    private List<ObservacionDto> observacion;
    private List<HistorialAcademicoDto> historialAcademico;
    private Boolean contrastacionSereci;
    private String estadoTramite;
    private Boolean esRezagado;
    private Integer gestion;
    private String nombreDepartamentoUe;
}
