package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.EstadisticasCacheDto;

public class EstadisticasCacheRowMapper implements RowMapper<EstadisticasCacheDto>{
    @Override
    public EstadisticasCacheDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        EstadisticasCacheDto dto = new EstadisticasCacheDto();
        dto.setIdEstadisticasCache(rs.getInt("id_estadisticas_cache"));
        dto.setTipo(rs.getString("tipo"));
        dto.setIdentificador(rs.getLong("identificador"));
        dto.setDatos(rs.getString("datos"));
        return dto;
    }
}
