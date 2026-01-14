package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.certificacion_backend.domain.models.SoftkeyTokenModel;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class SoftkeyTokenRepository {

    private static final String BASE_SELECT = """
            SELECT id, username, id_departamento, file_path
            FROM operativo.softkey_tokens
            """;

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public Optional<SoftkeyTokenModel> findByUsername(String username) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("username", username);
        try {
            SoftkeyTokenModel result = jdbcTemplate.queryForObject(
                    BASE_SELECT + " WHERE username = :username LIMIT 1",
                    params,
                    new SoftkeyTokenRowMapper());
            return Optional.ofNullable(result);
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    public SoftkeyTokenModel upsert(String username, Integer idDepartamento, String filePath) {
        String sql = """
                INSERT INTO operativo.softkey_tokens (username, id_departamento, file_path)
                VALUES (:username, :idDepartamento, :filePath)
                ON CONFLICT (username)
                DO UPDATE SET id_departamento = EXCLUDED.id_departamento,
                              file_path = EXCLUDED.file_path
                RETURNING id, username, id_departamento, file_path
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("username", username)
                .addValue("idDepartamento", idDepartamento)
                .addValue("filePath", filePath);
        return jdbcTemplate.queryForObject(sql, params, new SoftkeyTokenRowMapper());
    }

    private static class SoftkeyTokenRowMapper implements RowMapper<SoftkeyTokenModel> {
        @SuppressWarnings("null")
        @Override
        public SoftkeyTokenModel mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            return SoftkeyTokenModel.builder()
                    .id(rs.getLong("id"))
                    .username(rs.getString("username"))
                    .idDepartamento(rs.getInt("id_departamento"))
                    .filePath(rs.getString("file_path"))
                    .build();
        }
    }
}
