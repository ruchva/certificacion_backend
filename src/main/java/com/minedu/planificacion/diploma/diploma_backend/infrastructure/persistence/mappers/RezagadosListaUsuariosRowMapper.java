package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosListaUsuariosDto;

public class RezagadosListaUsuariosRowMapper implements RowMapper<RezagadosListaUsuariosDto> {
    @Override
    public RezagadosListaUsuariosDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        RezagadosListaUsuariosDto dto = new RezagadosListaUsuariosDto();
        dto.setIdUsuario(rs.getLong("id_usuario"));
        dto.setUsuario(rs.getLong("usuario"));
        dto.setIdPersona(rs.getLong("id_persona"));
        dto.setRolNombre(rs.getString("rol_nombre"));
        dto.setRol(rs.getString("rol"));
        dto.setIdDepartamento(rs.getInt("id_departamento"));
        dto.setIdDistrito(rs.getLong("id_distrito"));
        return dto;
    }
}
