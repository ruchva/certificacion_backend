package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InformacionEstudianteDto implements
        com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.InformacionEstudianteProjection {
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
    private Integer codigoRue;
    private String nombreUnidadEducativa;
    private String nombreDepartamento;
    private Integer codigoDepartamento;
    private String nombreDistrito;
    private Integer codigoDistrito;
    private String nombreProvincia;
    private String nombreLocalidad;
    private String pais;
    private boolean esObservado;
    private String lugarNacimiento;
    private List<ObservacionDto> observacion;
    private List<HistorialAcademicoDto> historialAcademico;
    private Boolean contrastacionSereci;
    private String expedidoId;
    private String estadoProceso;
    private String idTramite;
    private String estadoTramite;
    private Integer gestion;
}
