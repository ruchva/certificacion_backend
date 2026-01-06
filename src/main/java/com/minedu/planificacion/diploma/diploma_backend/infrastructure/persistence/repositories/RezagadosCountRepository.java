package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosCountEstudianteEstadoAndCodigoRueAndParaleloAndBusquedaDto;
import com.minedu.planificacion.diploma.diploma_backend.helpers.BandejaStringToList;

@Repository
public class RezagadosCountRepository {
    private static final String PARAM_CODIGO_RUE = "codigoRue";
	private static final String PARAM_PARALELO = "paralelo";
	private static final String PARAM_BUSQUEDA = "busqueda";

	private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

	public RezagadosCountRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
		this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
	}

	public RezagadosCountEstudianteEstadoAndCodigoRueAndParaleloAndBusquedaDto countEstudianteEstadoAndCodigoRueAndParaleloAndBusqueda(
		List<String> estados,
		Integer codigoRue,
		Integer codigoDepartamento,
		String paralelo,
		String busqueda,
		List<String> estadoMatricula,
		String busquedaTipo,
		Integer gestion,
		boolean esRezagado
	) {
		String estadoMatriculaSql = BandejaStringToList.toSqlList(estadoMatricula);
		String estadosSql = BandejaStringToList.toSqlList(estados);

		String sqlRueDistrito = "";

		if (codigoRue != null) {
			sqlRueDistrito = String.format("e.cod_ue_id = %s", codigoRue);
		} else if (codigoDepartamento != null) {
			sqlRueDistrito = String.format("e.codigo_departamento = %s", codigoDepartamento);
		}


		String sql = String.format("""
			SELECT COUNT(*) as total
			FROM operativo.vw_estudiantes_diploma_documento_6to e
			WHERE
			%s
			%s
			%s
			%s
			%s
			%s
			and e.es_rezagado = :esRezagado
			""",
			sqlRueDistrito,
			paralelo != null ? String.format("AND e.paralelo = '%s'", paralelo) : "",
			busqueda != null ? String.format("AND e.%s ilike concat('%%', :busqueda, '%%')", busquedaTipo != null ? busquedaTipo : "nombre") : "",
			estadoMatriculaSql.length() > 0 ? String.format("AND e.estado_matricula ILIKE ANY (ARRAY[%s]::text[])", estadoMatriculaSql) : "",
			estadosSql.length() > 0 ? String.format("AND e.estado_tramite IN (%s)", estadosSql) : "",
			gestion != null ? String.format("AND e.gestion = %s", gestion) : ""
		);

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("busqueda", busqueda)
				.addValue("esRezagado", esRezagado);

		return namedParameterJdbcTemplate.queryForObject(sql, params, (rs, rowNum) -> {
			RezagadosCountEstudianteEstadoAndCodigoRueAndParaleloAndBusquedaDto dto = new RezagadosCountEstudianteEstadoAndCodigoRueAndParaleloAndBusquedaDto();
			dto.setTotal(rs.getInt("total"));
			return dto;
		});
	}
}
