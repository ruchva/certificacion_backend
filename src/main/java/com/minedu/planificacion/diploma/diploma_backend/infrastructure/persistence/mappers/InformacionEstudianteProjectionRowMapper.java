package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.InformacionEstudianteProjection;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionEstudianteDto;

public class InformacionEstudianteProjectionRowMapper implements RowMapper<InformacionEstudianteProjection> {

  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  @Override
  public InformacionEstudianteProjection mapRow(ResultSet rs, int rowNum) throws SQLException {
    InformacionEstudianteDto projection = new InformacionEstudianteDto();
    projection.setCodigoRude(rs.getString("codigo_rude"));
    projection.setCodigoRue(rs.getInt("codigo_rue"));
    projection.setApPaterno(rs.getString("ap_paterno"));
    projection.setApMaterno(rs.getString("ap_materno"));
    projection.setNombre(rs.getString("nombre"));

    // se obtiene la fecha de nacimiento directamente como LocalDate desde la base
    // de datos. Esto ignora la hora y solo toma año-mes-día.
    LocalDate fecha = rs.getObject("fecha_nacimiento", LocalDate.class);
    if (fecha != null) {
      projection.setFechaNacimiento(fecha.format(DATE_FORMATTER));
    }

    projection.setGenero(rs.getString("genero"));
    projection.setCedula(rs.getString("cedula"));
    projection.setExpedidoId(rs.getString("expedido_id"));
    projection.setDni(rs.getString("dni"));
    projection.setParalelo(rs.getString("paralelo"));
    projection.setEstadoProceso(rs.getString("estado_proceso"));
    projection.setEstadoMatricula(rs.getString("estado_matricula"));
    projection.setNombreProvincia(rs.getString("provincia"));
    projection.setNombreLocalidad(rs.getString("localidad"));
    projection.setPais(rs.getString("pais"));
    projection.setLugarNacimiento(rs.getString("lugar_nacimiento"));
    projection.setCodigoDepartamento(rs.getInt("codigo_departamento"));
    projection.setNombreDistrito(rs.getString("nombre_distrito"));
    projection.setCodigoDistrito(rs.getInt("codigo_distrito"));
    projection.setArchivoFotoDigitalEstado(rs.getBoolean("archivo_foto_digital_estado"));
    projection.setArchivoFotoDigital(rs.getString("archivo_foto_digital"));
    projection.setArchivoDeclaracionJuradaEstado(rs.getBoolean("archivo_declaracion_jurada_estado"));
    projection.setArchivoDeclaracionJurada(rs.getString("archivo_declaracion_jurada"));
    projection.setArchivoDeclaracionJuradaFirmadaEstado(rs.getBoolean("archivo_declaracion_jurada_firmada_estado"));
    projection.setArchivoDeclaracionJuradaFirmada(rs.getString("archivo_declaracion_jurada_firmada"));
    projection.setIdTramite(rs.getString("id_tramite"));
    projection.setEstadoTramite(rs.getString("estado_tramite"));
    projection.setNombreDepartamento(rs.getString("nombre_departamento"));
    projection.setContrastacionSereci(rs.getBoolean("contrastacion_sereci"));
    projection.setNombreUnidadEducativa(rs.getString("nombre_unidad_educativa"));
    projection.setGestion(rs.getInt("gestion"));

    return projection;
  }
}
