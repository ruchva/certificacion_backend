package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.SincronizarTramitesEstudiantesDto;

public class SincronizarTramitesEstudiantesDtoRowMapper implements RowMapper<SincronizarTramitesEstudiantesDto> {

    @Override
    public SincronizarTramitesEstudiantesDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        SincronizarTramitesEstudiantesDto dto = new SincronizarTramitesEstudiantesDto();
        dto.setTramites(rs.getString("tramites"));
        dto.setEstudiantes(rs.getString("estudiantes"));
        return dto;
    }
}
