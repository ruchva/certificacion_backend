package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.SincronizarEstudiantesTramitesDto;

public class SincronizarEstudiantesTramitesDtoRowMapper implements RowMapper<SincronizarEstudiantesTramitesDto> {

    @Override
    public SincronizarEstudiantesTramitesDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        SincronizarEstudiantesTramitesDto dto = new SincronizarEstudiantesTramitesDto();
        dto.setEstudiantes(rs.getString("estudiantes"));
        dto.setTramites(rs.getString("tramites"));
        return dto;
    }
}
