package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.namedparam.EmptySqlParameterSource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.SincronizarEstudiantesDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.SincronizarEstudiantesTramitesDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.SincronizarTramitesDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.SincronizarTramitesEstudiantesDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.SincronizarEstudiantesDtoRowMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.SincronizarEstudiantesTramitesDtoRowMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.SincronizarTramitesDtoRowMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.SincronizarTramitesEstudiantesDtoRowMapper;

@Repository
public class SincronizarEstudiantesTramitesRepository {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public SincronizarEstudiantesTramitesRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    public SincronizarEstudiantesDto totalEstudiantes() {
        String sql = """
                    SELECT count(*) as total_estudiantes
                    FROM sie_fdw.vw_datos_estudiantes_6to est
                """;
        return namedParameterJdbcTemplate.queryForObject(sql, new EmptySqlParameterSource(),
                new SincronizarEstudiantesDtoRowMapper());
    }

    public SincronizarTramitesDto totalTramites() {
        String sql = """
                    SELECT count(*) as total_tramites
                    FROM operativo.tramites t
                """;
        return namedParameterJdbcTemplate.queryForObject(sql, new EmptySqlParameterSource(),
                new SincronizarTramitesDtoRowMapper());
    }

    public List<SincronizarEstudiantesTramitesDto> registrosEstudiantesTramites() {
        String sql = """
                    SELECT est.codigo_rude as estudiantes, t.codigo_rude as tramites
                    FROM sie_fdw.vw_datos_estudiantes_6to est
                    LEFT JOIN operativo.tramites t on est.codigo_rude = t.codigo_rude
                    WHERE t.codigo_rude is null
                """;
        return namedParameterJdbcTemplate.query(sql, new SincronizarEstudiantesTramitesDtoRowMapper());
    }

    public List<SincronizarTramitesEstudiantesDto> registrosTramitesEstudiantes() {
        String sql = """
                    SELECT t.codigo_rude as tramites, est.codigo_rude as estudiantes
                    FROM operativo.tramites t
                    LEFT JOIN sie_fdw.vw_datos_estudiantes_6to est on t.codigo_rude = est.codigo_rude
                    WHERE est.codigo_rude is null
                """;
        return namedParameterJdbcTemplate.query(sql, new SincronizarTramitesEstudiantesDtoRowMapper());
    }

    public int insertTramites(
            String codigoRude,
            String estado,
            LocalDate fechaRegistro,
            LocalDate fechaLimite,
            Integer tipoTramite,
            String usuarioRegistro) {
        String sql = """
                        INSERT INTO operativo.tramites(codigo_rude, estado, fecha_registro, fecha_limite, tipo_tramite, usuario_registro)
                        VALUES (:codigoRude, :estado, :fechaRegistro, :fechaLimite, :tipoTramite, :usuarioRegistro)
                    """;
        return namedParameterJdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("codigoRude", codigoRude)
                .addValue("estado", estado)
                .addValue("fechaRegistro", fechaRegistro)
                .addValue("fechaLimite", fechaLimite)
                .addValue("tipoTramite", tipoTramite)
                .addValue("usuarioRegistro", usuarioRegistro));
    }
}
