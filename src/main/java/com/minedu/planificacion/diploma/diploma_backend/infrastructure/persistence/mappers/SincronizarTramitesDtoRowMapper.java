package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.SincronizarTramitesDto;

public class SincronizarTramitesDtoRowMapper implements RowMapper<SincronizarTramitesDto> {

    @Override
    public SincronizarTramitesDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        SincronizarTramitesDto dto = new SincronizarTramitesDto();
        dto.setTotalTramites(rs.getLong("total_tramites"));
        return dto;
    }
}
