package com.minedu.planificacion.diploma.diploma_backend.application.dto;

public interface BandejaEstadoEstudiantesModelDto {
    Integer getIdEstudiante();
    String getCodSieUe();
    String getCodigoRude();
    String getApPaterno();
    String getApMaterno();
    String getNombre();
    String getFechaNacimiento();
    String getGenero();
    String getCi();
    String getCiComplemento();
    String getDni();
    Integer getCodigoRue();
    String getParalelo();
    String getEstadoMatricula();

    String getArchivoFotoDigital();
    Boolean getArchivoFotoDigitalEstado();

    String getArchivoDeclaracionJurada();
    Boolean getArchivoDeclaracionJuradaEstado();

    String getArchivoDeclaracionJuradaFirmada();
    Boolean getArchivoDeclaracionJuradaFirmadaEstado();

    String getEstadoDescripcion();
}
