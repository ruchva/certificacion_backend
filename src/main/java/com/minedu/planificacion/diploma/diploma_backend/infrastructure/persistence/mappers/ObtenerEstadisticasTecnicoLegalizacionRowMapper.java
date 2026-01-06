package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObtenerEstadisticasTecnicoLegalizacionDto;

public class ObtenerEstadisticasTecnicoLegalizacionRowMapper implements RowMapper<ObtenerEstadisticasTecnicoLegalizacionDto> {
    
    @Override
    public ObtenerEstadisticasTecnicoLegalizacionDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        ObtenerEstadisticasTecnicoLegalizacionDto dto = new ObtenerEstadisticasTecnicoLegalizacionDto();
        dto.setTotalEstudiantesInscritos(rs.getLong("total_estudiantes_inscritos"));
        dto.setTotalFotografia(rs.getLong("total_fotografia"));
        dto.setTotalDeclaracionJurada(rs.getLong("total_declaracion_jurada"));
        dto.setTotalDeclaracionJuradaDirectores(rs.getLong("total_declaracion_jurada_directores"));
        dto.setTotalCorrecciones(rs.getLong("total_correcciones"));
        dto.setTotalRevision(rs.getLong("total_revision"));
        dto.setTotalGeneracion(rs.getLong("total_generacion"));
        dto.setTotalEntrega(rs.getLong("total_entrega"));
        return dto;
    }
}
