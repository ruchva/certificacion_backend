package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObservacionDto;
import com.minedu.planificacion.diploma.diploma_backend.domain.exceptions.QueryException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
@RequiredArgsConstructor
public class ObservacionRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private static final String PARAM_TIPO = "tipo";
    private static final String PARAM_ID = "id";
    private static final String PARAM_CODIGO_RUDE = "codigoRude";

    /**
     * Lista observaciones por tipo, ordenadas por ID.
     */
    public List<ObservacionDto> listarPorTipo(String tipo) {
        String sql = """
                SELECT id, tipo, glosa, true AS estado, '' AS fechaRegistro
                FROM operativo.observaciones
                WHERE tipo = :tipo
                ORDER BY id;
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue(PARAM_TIPO, tipo);

        return jdbcTemplate.query(sql, params, new BeanPropertyRowMapper<>(ObservacionDto.class));
    }

    /**
     * Busca una observación por su ID.
     */
    public Optional<ObservacionDto> findById(int id) {
        String sql = """
                SELECT id, tipo, glosa
                FROM operativo.observaciones
                WHERE id = :id;
                """;

        MapSqlParameterSource params = new MapSqlParameterSource().addValue(PARAM_ID, id);

        try {
            ObservacionDto dto = jdbcTemplate.queryForObject(sql, params, new BeanPropertyRowMapper<>(ObservacionDto.class));
            return Optional.ofNullable(dto);
        } catch (EmptyResultDataAccessException e) {
            log.info("No se encontró observación con id={}", id);
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error al consultar observación con id={}", id, e);
            throw new QueryException("Error al consultar observación", e);
        }
    }

    /**
     * Busca observaciones asociadas a un estudiante por su código RUDE.
     *
     * @param codigoRude código RUDE del estudiante
     * @return lista de observaciones relacionadas al trámite del estudiante
     */
    public List<ObservacionDto> findByCodigoRude(String codigoRude) {
        String sql = """
            select 
            coalesce(obs.id, obs_cus.id) as id,
            coalesce(obs.tipo, obs_cus.tipo) as tipo,
            coalesce(obs.glosa, obs_cus.glosa) as glosa,
            to_char(tra_obs.fecha_registro, 'YYYY-MM-DD"T"HH24:MI:SS') as fecha_registro,
            coalesce(tra_obs.estado, false) as estado
            from operativo.tramites tra
            inner join operativo.tramite_observaciones tra_obs on tra.id_tramite = tra_obs.id_tramite
            left join operativo.observaciones obs on tra_obs.id_observacion = obs.id
            left join operativo.observaciones_custom obs_cus on tra_obs.id_observacion_custom = obs_cus.id
            where tra.codigo_rude = :codigoRude
            order by tra_obs.fecha_registro desc
        """;
        MapSqlParameterSource params = new MapSqlParameterSource().addValue(PARAM_CODIGO_RUDE, codigoRude);

        try {
            return jdbcTemplate.query(sql, params, new BeanPropertyRowMapper<>(ObservacionDto.class));
        } catch (Exception e) {
            log.error("Error al consultar observaciones por código RUDE={}", codigoRude, e);
            throw new QueryException("Error al consultar observaciones por código RUDE", e);
        }
    }
}
