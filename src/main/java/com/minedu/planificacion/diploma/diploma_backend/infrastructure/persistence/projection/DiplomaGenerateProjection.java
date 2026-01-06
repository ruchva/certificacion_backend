package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection;

public interface DiplomaGenerateProjection {

    String getSerie();
    String getDepartamento();
    Long getDistrito();
    Long getCodigoRue();
    String getParalelo();
    String getCodigoRude();
    String getEspecialidad();
    String getNombreCompleto();
    String getLugarNacimiento();
    String getFechaNacimiento();
    String getCiudadEmision();
    String getDiaEmision();
    String getMesAnioEmision();
    String getCodigoBarras2();
    String getFirma1();
    //String getFirma2();
    String getCargo1();
    //String getCargo2();
    Long getIdTramite();
    String getFotoPath();

}
