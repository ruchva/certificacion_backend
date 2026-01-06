package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.EstudiantesDiplomaDocumentoDto;
import com.minedu.planificacion.diploma.diploma_backend.helpers.BandejaStringToList;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.TodosEstudiantesDiplomaDocumentoRowMapper;

@Repository
public class BandejasListRepository {
	private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

	public BandejasListRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
		this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
	}

	private final String sqlRawSelect = """
			select
			e.codigo_rude as codigo_rude,
			e.cod_ue_id as cod_ue_id,
			e.nombre_unidad_educativa as nombre_unidad_educativa,
			e.ap_paterno as ap_paterno,
			e.ap_materno as ap_materno,
			e.nombre as nombre,
			e.fecha_nacimiento as fecha_nacimiento,
			e.genero as genero,
			e.empareja_sereci as empareja_sereci,
			e.cedula as cedula,
			e.expedido_id as expedido_id,
			e.dni as dni,
			e.paralelo as paralelo,
			e.estado_matricula as estado_matricula,
			e.estado_proceso as estado_proceso,
			e.provincia as provincia,
			e.localidad as localidad,
			e.pais as pais,
			e.nombre_departamento as nombre_departamento,
			e.codigo_departamento as codigo_departamento,
			e.nombre_distrito as nombre_distrito,
			e.codigo_distrito as codigo_distrito,
			e.archivo_foto_digital_estado as archivo_foto_digital_estado,
			e.archivo_foto_digital as archivo_foto_digital,
			e.archivo_declaracion_jurada_estado as archivo_declaracion_jurada_estado,
			e.archivo_declaracion_jurada as archivo_declaracion_jurada,
			e.archivo_declaracion_jurada_firmada_estado as archivo_declaracion_jurada_firmada_estado,
			e.archivo_declaracion_jurada_firmada as archivo_declaracion_jurada_firmada,
			e.id_tramite as id_tramite,
			e.estado_tramite as estado_tramite,
			e.es_rezagado as es_rezagado,
			e.gestion as gestion,
			e.nombre_departamento_ue as nombre_departamento_ue
			""";

	public List<EstudiantesDiplomaDocumentoDto> listEstudianteEstadoAndCodigoRueAndParaleloAndBusqueda(
		List<String> estados,
		int codigoRue,
		String paralelo,
		String busqueda,
		Integer limit,
		Integer offset,
		List<String> estadoMatricula,
		String busquedaTipo,
		String column,
		String order,
		Integer gestion
	) {
		return listEstudianteEstadoAndCodigoRueAndParaleloAndBusqueda(
			estados,
			codigoRue,
			paralelo,
			busqueda,
			limit,
			offset,
			estadoMatricula,
			busquedaTipo,
			column,
			order,
			gestion,
			false
		);
	}

	public List<EstudiantesDiplomaDocumentoDto> listEstudianteEstadoAndCodigoRueAndParaleloAndBusqueda(
		List<String> estados,
		int codigoRue,
		String paralelo,
		String busqueda,
		Integer limit,
		Integer offset,
		List<String> estadoMatricula,
		String busquedaTipo,
		String column,
		String order,
		Integer gestion,
		boolean esRezagado
	) {
		String estadoMatriculaSql = BandejaStringToList.toSqlList(estadoMatricula);
		String estadosSql = BandejaStringToList.toSqlList(estados);

		String sql = String.format("""
				%s
				FROM operativo.vw_estudiantes_diploma_documento_6to e
				WHERE e.cod_ue_id = :codigoRue
				AND e.paralelo = :paralelo
				AND e.%s ilike concat('%%', :busqueda, '%%')
				AND e.estado_matricula ILIKE ANY (ARRAY[%s]::text[])
				AND e.estado_tramite IN (%s)
				%s
				ORDER BY e.%s %s, e.ap_materno ASC, e.nombre ASC
				LIMIT :limit offset :offset
				""",
				sqlRawSelect,
				(busquedaTipo.length()>0?busquedaTipo:"nombre"),
				estadoMatriculaSql,
				estadosSql,
				gestion != null ? String.format("AND e.gestion = %s", gestion) : "",
				column,
				order
		);


		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("codigoRue", codigoRue)
				.addValue("paralelo", paralelo)
				.addValue("busqueda", busqueda)
				.addValue("esRezagado", esRezagado)
				.addValue("limit", limit)
				.addValue("offset", offset);

		return namedParameterJdbcTemplate.query(sql, params, new TodosEstudiantesDiplomaDocumentoRowMapper());
	}

	public List<EstudiantesDiplomaDocumentoDto> listEstudianteEstadoAndCodigoRueAndParalelo(
		List<String> estados,
		int codigoRue,
		String paralelo,
		Integer limit,
		Integer offset,
		List<String> estadoMatricula,
		String column,
		String order,
		Integer gestion
	) {
		return listEstudianteEstadoAndCodigoRueAndParalelo(
			estados,
			codigoRue,
			paralelo,
			limit,
			offset,
			estadoMatricula,
			column,
			order,
			gestion,
			false
		);
	}

	public List<EstudiantesDiplomaDocumentoDto> listEstudianteEstadoAndCodigoRueAndParalelo(
		List<String> estados,
		int codigoRue,
		String paralelo,
		Integer limit,
		Integer offset,
		List<String> estadoMatricula,
		String column,
		String order,
		Integer gestion,
		boolean esRezagado
	) {
		String estadoMatriculaSql = BandejaStringToList.toSqlList(estadoMatricula);
		String estadosSql = BandejaStringToList.toSqlList(estados);

		String sql = String.format("""
				%s, e.cod_ue_id as codigo_rue
				FROM operativo.vw_estudiantes_diploma_documento_6to e
				WHERE e.cod_ue_id = :codigoRue
				AND e.paralelo = :paralelo
				AND e.estado_matricula ILIKE ANY (ARRAY[%s]::text[])
				AND e.estado_tramite IN (%s)
				%s
				ORDER BY e.%s %s, e.ap_materno ASC, e.nombre ASC
				LIMIT :limit offset :offset
				""",
				sqlRawSelect,
				estadoMatriculaSql,
				estadosSql,
				gestion != null ? String.format("AND e.gestion = %s", gestion) : "",
				column,
				order
			);

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("codigoRue", codigoRue)
				.addValue("paralelo", paralelo)
				.addValue("esRezagado", esRezagado)
				.addValue("limit", limit)
				.addValue("offset", offset);

		return namedParameterJdbcTemplate.query(sql, params, new TodosEstudiantesDiplomaDocumentoRowMapper());
	}

	public List<EstudiantesDiplomaDocumentoDto> listEstudianteEstadoAndCodigoRueAndBusqueda(
			List<String> estados,
			int codigoRue,
			String busqueda,
			Integer limit,
			Integer offset,
			List<String> estadoMatricula,
			String busquedaTipo,
			String column,
			String order,
			Integer gestion
		) {
			return listEstudianteEstadoAndCodigoRueAndBusqueda(
				estados,
				codigoRue,
				busqueda,
				limit,
				offset,
				estadoMatricula,
				busquedaTipo,
				column,
				order,
				gestion,
				false
			);
		}

	public List<EstudiantesDiplomaDocumentoDto> listEstudianteEstadoAndCodigoRueAndBusqueda(
			List<String> estados,
			int codigoRue,
			String busqueda,
			Integer limit,
			Integer offset,
			List<String> estadoMatricula,
			String busquedaTipo,
			String column,
			String order,
			Integer gestion,
			boolean esRezagado
		) {
		String estadoMatriculaSql = BandejaStringToList.toSqlList(estadoMatricula);
		String estadosSql = BandejaStringToList.toSqlList(estados);

		String sql = String.format("""
				%s
				FROM operativo.vw_estudiantes_diploma_documento_6to e
				WHERE e.cod_ue_id = :codigoRue
				AND e.%s ilike concat('%%', :busqueda, '%%')
				AND e.estado_matricula ILIKE ANY (ARRAY[%s]::text[])
				AND e.estado_tramite IN (%s)
				%s
				ORDER BY e.%s %s, e.ap_materno ASC, e.nombre ASC
				LIMIT :limit offset :offset
				""",
				sqlRawSelect,
				(busquedaTipo.length() > 0 ? busquedaTipo : "nombre"),
				estadoMatriculaSql,
				estadosSql,
				gestion != null ? String.format("AND e.gestion = %s", gestion) : "",
				column,
				order
			);

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("codigoRue", codigoRue)
				.addValue("busqueda", busqueda)
				.addValue("esRezagado", esRezagado)
				.addValue("limit", limit)
				.addValue("offset", offset);

		return namedParameterJdbcTemplate.query(sql, params, new TodosEstudiantesDiplomaDocumentoRowMapper());
	}

	public List<EstudiantesDiplomaDocumentoDto> listEstudianteEstadoAndBusqueda(
		List<String> estados,
			String busqueda,
			Integer limit,
			Integer offset,
			List<String> estadoMatricula,
			String busquedaTipo,
			String column,
			String order,
			Integer gestion
	) {
		return listEstudianteEstadoAndBusqueda(
			estados,
			busqueda,
			limit,
			offset,
			estadoMatricula,
			busquedaTipo,
			column,
			order,
			gestion,
			false
		);
	}

	public List<EstudiantesDiplomaDocumentoDto> listEstudianteEstadoAndBusqueda(
			List<String> estados,
			String busqueda,
			Integer limit,
			Integer offset,
			List<String> estadoMatricula,
			String busquedaTipo,
			String column,
			String order,
			Integer gestion,
			boolean esRezagado
		) {
		String estadoMatriculaSql = BandejaStringToList.toSqlList(estadoMatricula);
		String estadosSql = BandejaStringToList.toSqlList(estados);

		String sql = String.format("""
				%s
				FROM operativo.vw_estudiantes_diploma_documento_6to e
				WHERE e.%s ilike concat('%%', :busqueda, '%%')
				AND e.estado_matricula ILIKE ANY (ARRAY[%s]::text[])
				AND e.estado_tramite IN (%s)
				%s
				ORDER BY e.%s %s, e.ap_materno ASC, e.nombre ASC
				LIMIT :limit offset :offset
				""",
				sqlRawSelect,
				(busquedaTipo.length() > 0 ? busquedaTipo : "nombre"),
				estadoMatriculaSql,
				estadosSql,
				gestion != null ? String.format("AND e.gestion = %s", gestion) : "",
				column,
				order
			);

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("busqueda", busqueda)
				.addValue("esRezagado", esRezagado)
				.addValue("limit", limit)
				.addValue("offset", offset);

		return namedParameterJdbcTemplate.query(sql, params, new TodosEstudiantesDiplomaDocumentoRowMapper());
	}

	public List<EstudiantesDiplomaDocumentoDto> listEstudianteEstadoAndCodigoRue(
		List<String> estados,
		int codigoRue,
		Integer limit,
		Integer offset,
		List<String> estadoMatricula,
		String column,
		String order,
		Integer gestion
	) {
		return listEstudianteEstadoAndCodigoRue(
			estados,
			codigoRue,
			limit,
			offset,
			estadoMatricula,
			column,
			order,
			gestion,
			false
		);
	}

	public List<EstudiantesDiplomaDocumentoDto> listEstudianteEstadoAndCodigoRue(
			List<String> estados,
			int codigoRue,
			Integer limit,
			Integer offset,
			List<String> estadoMatricula,
			String column,
			String order,
			Integer gestion,
			boolean esRezagado
		) {
		String estadoMatriculaSql = BandejaStringToList.toSqlList(estadoMatricula);
		String estadosSql = BandejaStringToList.toSqlList(estados);

		String sql = String.format("""
				%s
				FROM operativo.vw_estudiantes_diploma_documento_6to e
				WHERE e.cod_ue_id = :codigoRue
				AND e.estado_matricula ILIKE ANY (ARRAY[%s]::text[])
				AND e.estado_tramite IN (%s)
				%s
				ORDER BY e.%s %s, e.ap_paterno ASC, e.ap_materno ASC, e.nombre ASC
				LIMIT :limit offset :offset
				""",
				sqlRawSelect,
				estadoMatriculaSql,
				estadosSql,
				gestion != null ? String.format("AND e.gestion = %s", gestion) : "",
				column,
				order
			);

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("codigoRue", codigoRue)
				.addValue("esRezagado", esRezagado)
				.addValue("limit", limit)
				.addValue("offset", offset);

		return namedParameterJdbcTemplate.query(sql, params, new TodosEstudiantesDiplomaDocumentoRowMapper());
	}

	public List<EstudiantesDiplomaDocumentoDto> listEstudianteEstado(
		List<String> estados,
		Integer limit,
		Integer offset,
		List<String> estadoMatricula,
		String column,
		String order,
		Integer gestion
	) {
		return listEstudianteEstado(
			estados,
			limit,
			offset,
			estadoMatricula,
			column,
			order,
			gestion,
			false
		);
	}

	public List<EstudiantesDiplomaDocumentoDto> listEstudianteEstado(
			List<String> estados,
			Integer limit,
			Integer offset,
			List<String> estadoMatricula,
			String column,
			String order,
			Integer gestion,
			boolean esRezagado
		) {
		String estadoMatriculaSql = BandejaStringToList.toSqlList(estadoMatricula);
		String estadosSql = BandejaStringToList.toSqlList(estados);

		String sql = String.format("""
				%s
				FROM operativo.vw_estudiantes_diploma_documento_6to e
				WHERE e.estado_matricula ILIKE ANY (ARRAY[%s])
				AND e.estado_tramite IN (%s)
				%s
				ORDER BY e.%s %s, e.ap_materno ASC, e.nombre ASC
				LIMIT :limit offset :offset
				""",
				sqlRawSelect,
				estadoMatriculaSql,
				estadosSql,
				gestion != null ? String.format("AND e.gestion = %s", gestion) : "",
				column,
				order
			);

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("estados", estados)
				.addValue("esRezagado", esRezagado)
				.addValue("limit", limit)
				.addValue("offset", offset)
				.addValue("estadoMatricula", estadoMatricula);

		return namedParameterJdbcTemplate.query(sql, params, new TodosEstudiantesDiplomaDocumentoRowMapper());
	}
}
