package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.DirectorDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.DirectorProjection;

public class DirectorProjectionRowMapper implements RowMapper<DirectorProjection> {

    @Override
    public DirectorProjection mapRow(ResultSet rs, int rowNum) throws SQLException {
        DirectorDto director = new DirectorDto();
        director.setId(rs.getLong("id"));
        director.setCorreo(rs.getString("correo"));
        return director;
    }
}
