package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.EstadisticasCacheDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.EstadisticasCacheRowMapper;

@Repository
public class EstadisticasCacheRepository {
    private static final String PARAM_TIPO = "tipo";
    private static final String PARAM_IDENTIFICADOR = "identificador";
    private static final String PARAM_DATOS = "datos";

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public EstadisticasCacheRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
		this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
	}

    public EstadisticasCacheDto obtenerEstadisticas(String tipo, Long identificador) {
		String sql = """
            SELECT
            ec.id_estadisticas_cache as id_estadisticas_cache,
            ec.tipo as tipo,
            ec.identificador as identificador,
            ec.datos as datos
            FROM operativo.estadisticas_cache ec
            WHERE ec.tipo = :tipo AND ec.identificador = :identificador
        """;

		MapSqlParameterSource params = new MapSqlParameterSource()
        .addValue(PARAM_TIPO, tipo)
        .addValue(PARAM_IDENTIFICADOR, identificador);

		List<EstadisticasCacheDto> resultado = namedParameterJdbcTemplate.query(sql, params, new EstadisticasCacheRowMapper());
        return resultado.isEmpty() ? null : resultado.get(0);
	}

    public EstadisticasCacheDto insertarEstadisticas(String tipo, Long identificador, String datos) {
		String sql = """
            INSERT INTO operativo.estadisticas_cache (tipo, identificador, datos)
            VALUES (:tipo, :identificador, :datos)
            RETURNING id_estadisticas_cache, tipo, identificador, datos
        """;

		MapSqlParameterSource params = new MapSqlParameterSource()
        .addValue(PARAM_TIPO, tipo)
        .addValue(PARAM_IDENTIFICADOR, identificador)
        .addValue(PARAM_DATOS, datos, Types.OTHER);

		return namedParameterJdbcTemplate.queryForObject(sql, params, new EstadisticasCacheRowMapper());
	}

    public EstadisticasCacheDto actualizarEstadisticas(String tipo, Long identificador, String datos) {
		String sql = """
            UPDATE operativo.estadisticas_cache
            SET datos = :datos
            WHERE tipo = :tipo AND identificador = :identificador
            RETURNING id_estadisticas_cache, tipo, identificador, datos
        """;

		MapSqlParameterSource params = new MapSqlParameterSource()
        .addValue(PARAM_TIPO, tipo)
        .addValue(PARAM_IDENTIFICADOR, identificador)
        .addValue(PARAM_DATOS, datos, Types.OTHER);

		return namedParameterJdbcTemplate.queryForObject(sql, params, new EstadisticasCacheRowMapper());
	}

    public List<EstadisticasCacheDto> obtenerTodosEstadisticas(String tipo) {
		String sql = """
            SELECT
            ec.id_estadisticas_cache as id_estadisticas_cache,
            ec.tipo as tipo,
            ec.identificador as identificador,
            ec.datos as datos
            FROM operativo.estadisticas_cache ec
            WHERE ec.tipo = :tipo
        """;

        MapSqlParameterSource params = new MapSqlParameterSource()
            .addValue(PARAM_TIPO, tipo);

        List<EstadisticasCacheDto> resultado = namedParameterJdbcTemplate.query(sql, params, new EstadisticasCacheRowMapper());
        return resultado.isEmpty() ? new ArrayList<>() : resultado;
	}
}
