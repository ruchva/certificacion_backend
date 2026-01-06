package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObtenerEstadisticasDirectorUnidadEducativaDto;

public class ObtenerEstadisticasDirectorUnidadEducativaRowMapper implements RowMapper<ObtenerEstadisticasDirectorUnidadEducativaDto> {
    @Override
    public ObtenerEstadisticasDirectorUnidadEducativaDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        ObtenerEstadisticasDirectorUnidadEducativaDto dto = new ObtenerEstadisticasDirectorUnidadEducativaDto();
        dto.setTotalEstudiantesInscritos(rs.getLong("total_estudiantes_inscritos"));
        dto.setTotalEstudiantesCompletos(rs.getLong("total_estudiantes_completos"));
        dto.setTotalEstudiantesPendientes(rs.getLong("total_estudiantes_pendientes"));
        dto.setTotalEstudiantesObservados(rs.getLong("total_estudiantes_observados"));
        dto.setTotalCorrecciones(rs.getLong("total_correcciones"));
        dto.setTotalGeneracion(rs.getLong("total_generacion"));
        dto.setTotalRevision(rs.getLong("total_revision"));
        dto.setTotalDerivados(rs.getLong("total_derivados"));
        return dto;
    }
}
