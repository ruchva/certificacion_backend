package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosCambioEstadoDto;

public class RezagadosCambioEstadoRowMapper implements RowMapper<RezagadosCambioEstadoDto> {
    @Override
    public RezagadosCambioEstadoDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        RezagadosCambioEstadoDto dto = new RezagadosCambioEstadoDto();
        dto.setCodigoRude(rs.getString("codigo_rude"));
        dto.setEstado(rs.getString("estado"));
        dto.setFechaModificacion(rs.getTimestamp("fecha_modificacion").toLocalDateTime());
        dto.setEsRezagado(rs.getBoolean("es_rezagado"));
        return dto;
    }
}
