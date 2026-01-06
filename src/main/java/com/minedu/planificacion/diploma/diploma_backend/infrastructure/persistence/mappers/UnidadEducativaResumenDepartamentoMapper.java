package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaResumenDepartamentoDto;

public class UnidadEducativaResumenDepartamentoMapper implements RowMapper<UnidadEducativaResumenDepartamentoDto> {
    @Override
    public UnidadEducativaResumenDepartamentoDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        UnidadEducativaResumenDepartamentoDto dto = new UnidadEducativaResumenDepartamentoDto();
        dto.setDepartamento(rs.getString("departamento"));
        dto.setIdDistrito(rs.getInt("id_distrito"));
        dto.setDistrito(rs.getString("distrito"));
        dto.setUnidadesEducativas(rs.getInt("unidades_educativas"));
        dto.setTotalUnidadesEducativas(rs.getInt("total_unidades_educativas"));
        dto.setTotalEstudiantes(rs.getLong("total_estudiantes"));
        dto.setTotalRezagados(rs.getLong("total_rezagados"));
        dto.setTotalValidos(rs.getLong("total_validos"));
        dto.setTotalObservados(rs.getLong("total_observados"));
        dto.setTotalRegistros(rs.getInt("total_registros"));
        dto.setTotalEstudiantesGeneral(rs.getLong("total_estudiantes_general"));
        dto.setFirmaDigitalEstado(rs.getBoolean("firma_digital_estado"));
        dto.setFirmaDigitalPath(rs.getString("firma_digital_path"));
        dto.setCantidadImpresion(rs.getLong("cantidad_impresion"));
        dto.setEstado(rs.getLong("estado"));
        dto.setRevisionTecnica(rs.getLong("revision_tecnica"));
        dto.setNotasFinales(rs.getLong("notas_finales"));
        return dto;
    }
}
