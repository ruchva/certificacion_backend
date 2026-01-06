package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.SincronizarEstudiantesDto;

import org.springframework.jdbc.core.RowMapper;

public class SincronizarEstudiantesDtoRowMapper implements RowMapper<SincronizarEstudiantesDto> {
    public SincronizarEstudiantesDtoRowMapper() {
    }

    public SincronizarEstudiantesDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        SincronizarEstudiantesDto sincronizarEstudiantesDto = new SincronizarEstudiantesDto();
        sincronizarEstudiantesDto.setTotalEstudiantes(rs.getLong("total_estudiantes"));
        return sincronizarEstudiantesDto;
    }
}
