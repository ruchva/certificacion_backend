package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RezagadosActaAutorizacionEstudianteDto {
    private String codigoRude;
    private String cedula;
    private String apPaterno;
    private String apMaterno;
    private String nombre;
    private Boolean archivoFotoDigitalEstado;
    private Boolean archivoDeclaracionJuradaFirmadaEstado;
    private String estadoMatricula;
}
