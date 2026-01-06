package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.HistorialAcademicoDto;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor

public class HistorialAcademicoRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private static final String PARAM_CODIGO_RUDE = "codigoRude";

    public List<HistorialAcademicoDto> findHistorialAcademico(String codigoRude) {
        String sql = """
                SELECT *
                    FROM sie_fdw.vw_estudiantes_historial_academico
                    WHERE codigo_rude = :codigoRude
                    ORDER BY 
                        CASE estadomatricula
                            WHEN 'primero'  THEN 5
                            WHEN 'segundo'  THEN 4
                            WHEN 'tercero'  THEN 3
                            WHEN 'cuarto'   THEN 2
                            WHEN 'quinto'   THEN 1
                            ELSE 999
                        END,
                        gestion ASC,
                        id_inscripcion ASC;
                        """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue(PARAM_CODIGO_RUDE, codigoRude);
        return jdbcTemplate.query(sql, params, new BeanPropertyRowMapper<>(HistorialAcademicoDto.class));
    }

    public List<HistorialAcademicoDto> findHistorialAcademicoByRudeIn(List<String> rudes) {
        String sql = """
                SELECT *
                    FROM sie_fdw.vw_estudiantes_historial_academico
                    WHERE codigo_rude IN (:rudes)
                    ORDER BY 
                        CASE estadomatricula
                            WHEN 'primero'  THEN 5
                            WHEN 'segundo'  THEN 4
                            WHEN 'tercero'  THEN 3
                            WHEN 'cuarto'   THEN 2
                            WHEN 'quinto'   THEN 1
                            ELSE 999
                        END,
                        gestion ASC,
                        id_inscripcion ASC;
                        """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("rudes", rudes);
        return jdbcTemplate.query(sql, params, new BeanPropertyRowMapper<>(HistorialAcademicoDto.class));
    }
}
