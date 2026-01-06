package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.Arrays;
import java.util.List;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.CountEstudianteCodigoRudeDto;
import com.minedu.planificacion.diploma.diploma_backend.helpers.BandejaStringToList;

@Repository
public class BandejasCountRepository {
	private static final String PARAM_CODIGO_RUE = "codigoRue";
	private static final String PARAM_PARALELO = "paralelo";
	private static final String PARAM_BUSQUEDA = "busqueda";

	private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

	public BandejasCountRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
		this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
	}

	public CountEstudianteCodigoRudeDto countEstudianteEstadoAndCodigoRueAndParaleloAndBusqueda(
		List<String> estados,
		int codigoRue,
		String paralelo,
		String busqueda,
		List<String> estadoMatricula,
		String busquedaTipo,
		Integer gestion
	) {
		return countEstudianteEstadoAndCodigoRueAndParaleloAndBusqueda(
			estados,
			codigoRue,
			paralelo,
			busqueda,
			estadoMatricula,
			busquedaTipo,
			gestion,
			false
		);
	}

	public CountEstudianteCodigoRudeDto countEstudianteEstadoAndCodigoRueAndParaleloAndBusqueda(
		List<String> estados,
		int codigoRue,
		String paralelo,
		String busqueda,
		List<String> estadoMatricula,
		String busquedaTipo,
		Integer gestion,
		boolean esRezagado
	) {
		String estadoMatriculaSql = BandejaStringToList.toSqlList(estadoMatricula);
		String estadosSql = BandejaStringToList.toSqlList(estados);

		String sql = String.format("""
			SELECT COUNT(*) as total
			FROM operativo.vw_estudiantes_diploma_documento_6to e
			WHERE e.cod_ue_id = :codigoRue
			AND e.paralelo = :paralelo
			AND e.%s ilike concat('%%', :busqueda, '%%')
			AND e.estado_matricula ILIKE ANY (ARRAY[%s]::text[])
			AND e.estado_tramite IN (%s)
			%s
			""",
			(busquedaTipo.length() > 0 ? busquedaTipo : "nombre"),
			estadoMatriculaSql,
			estadosSql,
			gestion != null ? String.format("AND e.gestion = %s", gestion) : "",
			esRezagado
		);

		System.out.println(sql);
		System.out.println(sql);

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("codigoRue", codigoRue)
				.addValue("paralelo", paralelo)
				.addValue("busqueda", busqueda)
				.addValue("esRezagado", esRezagado);

		return namedParameterJdbcTemplate.queryForObject(sql, params, (rs, rowNum) -> {
			CountEstudianteCodigoRudeDto dto = new CountEstudianteCodigoRudeDto();
			dto.setTotal(rs.getInt("total"));
			return dto;
		});
	}

	public CountEstudianteCodigoRudeDto countEstudianteEstadoAndCodigoRueAndParalelo(
		List<String> estados,
		int codigoRue,
		String paralelo,
		List<String> estadoMatricula,
		Integer gestion
	) {
		return countEstudianteEstadoAndCodigoRueAndParalelo(
			estados,
			codigoRue,
			paralelo,
			estadoMatricula,
			gestion,
			false
		);
	}

	public CountEstudianteCodigoRudeDto countEstudianteEstadoAndCodigoRueAndParalelo(
		List<String> estados,
		int codigoRue,
		String paralelo,
		List<String> estadoMatricula,
		Integer gestion,
		boolean esRezagado
	) {
		String estadoMatriculaSql = BandejaStringToList.toSqlList(estadoMatricula);
		String estadosSql = BandejaStringToList.toSqlList(estados);

		String sql = String.format("""
				SELECT COUNT(*) AS total
				FROM operativo.vw_estudiantes_diploma_documento_6to e
				WHERE e.cod_ue_id = :codigoRue
				AND e.paralelo = :paralelo
				AND e.estado_matricula ILIKE ANY (ARRAY[%s]::text[])
				AND e.estado_tramite IN (%s)
				%s
				""",
				estadoMatriculaSql,
				estadosSql,
				gestion != null ? String.format("AND e.gestion = %s", gestion) : ""
			);
		
		System.out.println(sql);
		System.out.println(sql);

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("codigoRue", codigoRue)
				.addValue("paralelo", paralelo)
				.addValue("esRezagado", esRezagado);

		return namedParameterJdbcTemplate.queryForObject(sql, params, (rs, rowNum) -> {
			CountEstudianteCodigoRudeDto dto = new CountEstudianteCodigoRudeDto();
			dto.setTotal(rs.getInt("total"));
			return dto;
		});
	}

	public CountEstudianteCodigoRudeDto countEstudianteEstadoAndCodigoRueAndBusqueda(
		List<String> estados,
		int codigoRue,
		String busqueda,
		List<String> estadoMatricula,
		String busquedaTipo,
		Integer gestion
	) {
		return countEstudianteEstadoAndCodigoRueAndBusqueda(
			estados,
			codigoRue,
			busqueda,
			estadoMatricula,
			busquedaTipo,
			gestion,
			false
		);
	}

	public CountEstudianteCodigoRudeDto countEstudianteEstadoAndCodigoRueAndBusqueda(
			List<String> estados,
			int codigoRue,
			String busqueda,
			List<String> estadoMatricula,
			String busquedaTipo,
			Integer gestion,
			boolean esRezagado
		) {
		String estadoMatriculaSql = BandejaStringToList.toSqlList(estadoMatricula);
		String estadosSql = BandejaStringToList.toSqlList(estados);

		String sql = String.format("""
				SELECT COUNT(*) as total
				FROM operativo.vw_estudiantes_diploma_documento_6to e
				WHERE e.cod_ue_id = :codigoRue
				AND e.%s ilike concat('%%', :busqueda, '%%')
				AND e.estado_matricula ILIKE ANY (ARRAY[%s]::text[])
				AND e.estado_tramite IN (%s)
				%s
				""",
				(busquedaTipo.length() > 0 ? busquedaTipo : "nombre"),
				estadoMatriculaSql,
				estadosSql,
				gestion != null ? String.format("AND e.gestion = %s", gestion) : ""
			);

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("codigoRue", codigoRue)
				.addValue("busqueda", busqueda)
				.addValue("esRezagado", esRezagado);

		return namedParameterJdbcTemplate.queryForObject(sql, params, (rs, rowNum) -> {
			CountEstudianteCodigoRudeDto dto = new CountEstudianteCodigoRudeDto();
			dto.setTotal(rs.getInt("total"));
			return dto;
		});
	}

	public CountEstudianteCodigoRudeDto countEstudianteEstadoAndBusqueda(
			List<String> estados,
			String busqueda,
			List<String> estadoMatricula,
			String busquedaTipo,
			Integer gestion
		) {
			return countEstudianteEstadoAndBusqueda(
				estados,
				busqueda,
				estadoMatricula,
				busquedaTipo,
				gestion,
				false
			);
		}

	public CountEstudianteCodigoRudeDto countEstudianteEstadoAndBusqueda(
			List<String> estados,
			String busqueda,
			List<String> estadoMatricula,
			String busquedaTipo,
			Integer gestion,
			boolean esRezagado
		) {

		String estadoMatriculaSql = BandejaStringToList.toSqlList(estadoMatricula);
		String estadosSql = BandejaStringToList.toSqlList(estados);

		String sql = String.format("""
				SELECT COUNT(*) as total
				FROM operativo.vw_estudiantes_diploma_documento_6to e
				WHERE e.%s ilike concat('%%', :busqueda, '%%')
				AND e.estado_matricula ILIKE ANY (ARRAY[%s]::text[])
				AND e.estado_tramite IN (%s)
				%s
				""",
				(busquedaTipo.length()>0?busquedaTipo:"nombre"),
				estadoMatriculaSql,
				estadosSql,
				gestion != null ? String.format("AND e.gestion = %s", gestion) : ""
			);

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("busqueda", busqueda)
				.addValue("estadoMatricula", Arrays.asList(estadoMatricula))
				.addValue("estados", Arrays.asList(estados))
				.addValue("esRezagado", esRezagado);

		return namedParameterJdbcTemplate.queryForObject(sql, params, (rs, rowNum) -> {
			CountEstudianteCodigoRudeDto dto = new CountEstudianteCodigoRudeDto();
			dto.setTotal(rs.getInt("total"));
			return dto;
		});
	}

	public CountEstudianteCodigoRudeDto countEstudianteEstadoAndCodigoRue(
			List<String> estados,
			int codigoRue,
			List<String> estadoMatricula,
			Integer gestion
		) {
			return countEstudianteEstadoAndCodigoRue(
			estados,
			codigoRue,
			estadoMatricula,
			gestion,
			false
			);
		}

	public CountEstudianteCodigoRudeDto countEstudianteEstadoAndCodigoRue(
			List<String> estados,
			int codigoRue,
			List<String> estadoMatricula,
			Integer gestion,
			boolean esRezagado
		) {
		String estadoMatriculaSql = BandejaStringToList.toSqlList(estadoMatricula);
		String estadosSql = BandejaStringToList.toSqlList(estados);

		String sql = String.format("""
				SELECT COUNT(*) as total
				FROM operativo.vw_estudiantes_diploma_documento_6to e
				WHERE e.cod_ue_id = :codigoRue
				AND e.estado_matricula ILIKE ANY (ARRAY[%s]::text[])
				AND e.estado_tramite IN (%s)
				%s
				""",
				estadoMatriculaSql,
				estadosSql,
				gestion != null ? String.format("AND e.gestion = %s", gestion) : ""
			);

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("codigoRue", codigoRue)
				.addValue("estadoMatricula", Arrays.asList(estadoMatricula))
				.addValue("estados", Arrays.asList(estados))
				.addValue("esRezagado", esRezagado);

		return namedParameterJdbcTemplate.queryForObject(sql, params, (rs, rowNum) -> {
			CountEstudianteCodigoRudeDto dto = new CountEstudianteCodigoRudeDto();
			dto.setTotal(rs.getInt("total"));
			return dto;
		});
	}

	public CountEstudianteCodigoRudeDto countEstudianteEstado(
		List<String> estados,
		List<String> estadoMatricula,
		Integer gestion
	) {
		return countEstudianteEstado(estados, estadoMatricula, gestion, false);
	}

	public CountEstudianteCodigoRudeDto countEstudianteEstado(
		List<String> estados,
		List<String> estadoMatricula,
		Integer gestion,
		boolean esRezagado
	) {
		String estadoMatriculaSql = BandejaStringToList.toSqlList(estadoMatricula);
		String estadosSql = BandejaStringToList.toSqlList(estados);

		String sql = String.format("""
				SELECT COUNT(*) as total
				FROM operativo.vw_estudiantes_diploma_documento_6to e
				WHERE e.estado_matricula ILIKE ANY (ARRAY[%s])
				AND e.estado_tramite IN (%s)
				%s
				""",
				estadoMatriculaSql,
				estadosSql,
				gestion != null ? String.format("AND e.gestion = %s", gestion) : "",
				esRezagado
			);

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("estadoMatricula", Arrays.asList(estadoMatricula))
				.addValue("estados", Arrays.asList(estados))
				.addValue("esRezagado", esRezagado);

		return namedParameterJdbcTemplate.queryForObject(sql, params, (rs, rowNum) -> {
			CountEstudianteCodigoRudeDto dto = new CountEstudianteCodigoRudeDto();
			dto.setTotal(rs.getInt("total"));
			return dto;
		});
	}
}
