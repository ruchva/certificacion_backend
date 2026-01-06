package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.EstudiantesDiplomaDocumentoDto;

public class TodosEstudiantesDiplomaDocumentoRowMapper implements RowMapper<EstudiantesDiplomaDocumentoDto> {

    @Override
    public EstudiantesDiplomaDocumentoDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        EstudiantesDiplomaDocumentoDto dto = new EstudiantesDiplomaDocumentoDto();
        dto.setCodigoRude(rs.getString("codigo_rude"));
        dto.setCodUeId(rs.getLong("cod_ue_id"));
        dto.setCodigoRue(rs.getLong("codigo_rue"));
        dto.setNombreUnidadEducativa(rs.getString("nombre_unidad_educativa"));
        dto.setApPaterno(rs.getString("ap_paterno"));
        dto.setApMaterno(rs.getString("ap_materno"));
        dto.setNombre(rs.getString("nombre"));
        dto.setFechaNacimiento(rs.getString("fecha_nacimiento"));
        dto.setGenero(rs.getString("genero"));
        dto.setEmparejaSereci(rs.getBoolean("empareja_sereci"));
        dto.setCedula(rs.getString("cedula"));
        dto.setExpedidoId(rs.getLong("expedido_id"));
        dto.setDni(rs.getLong("dni"));
        dto.setParalelo(rs.getString("paralelo"));
        dto.setEstadoMatricula(rs.getString("estado_matricula"));
        dto.setEstadoProceso(rs.getString("estado_proceso"));
        dto.setProvincia(rs.getString("provincia"));
        dto.setLocalidad(rs.getString("localidad"));
        dto.setPais(rs.getString("pais"));
        dto.setNombreDepartamento(rs.getString("nombre_departamento"));
        dto.setCodigoDepartamento(rs.getLong("codigo_departamento"));
        dto.setNombreDistrito(rs.getString("nombre_distrito"));
        dto.setCodigoDistrito(rs.getLong("codigo_distrito"));
        dto.setArchivoFotoDigitalEstado(rs.getBoolean("archivo_foto_digital_estado"));
        dto.setArchivoFotoDigital(rs.getString("archivo_foto_digital"));
        dto.setArchivoDeclaracionJuradaEstado(rs.getBoolean("archivo_declaracion_jurada_estado"));
        dto.setArchivoDeclaracionJurada(rs.getString("archivo_declaracion_jurada"));
        dto.setArchivoDeclaracionJuradaFirmadaEstado(rs.getBoolean("archivo_declaracion_jurada_firmada_estado"));
        dto.setArchivoDeclaracionJuradaFirmada(rs.getString("archivo_declaracion_jurada_firmada"));
        dto.setIdTramite(rs.getLong("id_tramite"));
        dto.setEstadoTramite(rs.getString("estado_tramite"));
        dto.setEsRezagado(rs.getBoolean("es_rezagado"));
        dto.setGestion(rs.getInt("gestion"));
        dto.setNombreDepartamentoUe(rs.getString("nombre_departamento_ue"));
        return dto;
    }
}


