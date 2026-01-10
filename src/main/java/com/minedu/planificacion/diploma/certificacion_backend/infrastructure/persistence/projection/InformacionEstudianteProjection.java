package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.projection;

public interface InformacionEstudianteProjection {
    String getCodigoRude();

    String getApPaterno();

    String getApMaterno();

    String getNombre();

    String getFechaNacimiento();

    String getGenero();

    String getCedula();

    String getCedulaComplemento();

    String getDni();

    String getParalelo();

    String getEstadoMatricula();

    String getArchivoFotoDigital();

    Boolean getArchivoFotoDigitalEstado();

    String getArchivoDeclaracionJurada();

    Boolean getArchivoDeclaracionJuradaEstado();

    String getArchivoDeclaracionJuradaFirmada();

    Boolean getArchivoDeclaracionJuradaFirmadaEstado();

    Integer getCodigoRue();

    String getNombreUnidadEducativa();

    Integer getCodigoDepartamento();

    String getNombreDepartamento();

    Integer getCodigoDistrito();

    String getNombreDistrito();

    String getNombreProvincia();

    String getNombreLocalidad();

    String getPais();

    String getLugarNacimiento();

    Boolean getContrastacionSereci();

    String getExpedidoId();

    String getEstadoProceso();

    String getIdTramite();

    String getEstadoTramite();

    Integer getGestion();
}
