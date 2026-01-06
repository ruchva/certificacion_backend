package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection;

import java.util.Date;

public interface EstudianteFlatProjection {
    String getDepartamento();
    Integer getIdDistrito();
    Integer getIdEstudiante();
    String getCodSieUe();
    String getCodigoRude();
    String getApPaterno();
    String getApMaterno();
    String getNombre();
    Date getFechaNacimiento();
    String getGenero();
    String getCi();
    String getCiComplemento();
    String getDni();
    Integer getCodigoRue();
    String getParalelo();
    String getEstadoMatricula();
    String getArchivoFotoDigital();
    String getArchivoFotoDigitalEstado();
    String getArchivoDeclaracionJurada();
    String getArchivoDeclaracionJuradaEstado();
    Integer getTramite();
}
