package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosCambioEstadoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosTramitesListaDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.RezagadosCambioEstadoRowMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.RezagadosTramitesListaRowMapper;

@Repository
public class RezagadosRepository {
	private static final String PARAM_ESTADO = "estado";
	private static final String PARAM_FECHA_MODIFICACION = "fechaModificacion";
	private static final String PARAM_CODIGO_RUDE = "codigoRude";

	@Autowired
	private NamedParameterJdbcTemplate jdbc;

	@Autowired
	private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

	public RezagadosCambioEstadoDto actualizar(String codigoRude, String estado, LocalDateTime fechaModificacion) {
		String sql = """
					UPDATE operativo.tramites
					SET estado = :estado, fecha_modificacion = :fechaModificacion
					WHERE codigo_rude = :codigoRude
					RETURNING codigo_rude, estado, fecha_modificacion, es_rezagado;
				""";

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("estado", estado)
				.addValue("fechaModificacion", fechaModificacion)
				.addValue("codigoRude", codigoRude);

		return namedParameterJdbcTemplate.queryForObject(sql, params, new RezagadosCambioEstadoRowMapper());
	}

	public RezagadosTramitesListaDto tramiteEstadoCodigoRude(String codigoRude) {
		String sql = """
					select
					t.id_tramite,
					t.codigo_rude,
					t.estado,
					t.fecha_registro,
					t.fecha_limite,
					t.observacion,
					t.id_revisor,
					t.tipo_tramite,
					t.usuario_registro,
					t.fecha_modificacion,
					t.usuario_modificacion,
					t.es_rezagado,
					t.estado_anterior
					from operativo.tramites t
					where t.codigo_rude = :codigoRude
				""";

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("codigoRude", codigoRude);

		return namedParameterJdbcTemplate.queryForObject(sql, params, new RezagadosTramitesListaRowMapper());
	}

	public RezagadosTramitesListaDto actualizarEstadoBandejaCodigoRude(String codigoRude, String estado, LocalDateTime fechaModificacion, String estadoAnterior) {
		String sql = """
					UPDATE operativo.tramites
					SET estado = :estado, fecha_modificacion = :fechaModificacion, estado_anterior = :estadoAnterior
					WHERE codigo_rude = :codigoRude
					RETURNING id_tramite,
					codigo_rude,
					estado,
					fecha_registro,
					fecha_limite,
					observacion,
					id_revisor,
					tipo_tramite,
					usuario_registro,
					fecha_modificacion,
					usuario_modificacion,
					es_rezagado,
					estado_anterior
				""";

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("estado", estado)
				.addValue("fechaModificacion", fechaModificacion)
				.addValue("estadoAnterior", estadoAnterior)
				.addValue("codigoRude", codigoRude);

		return namedParameterJdbcTemplate.queryForObject(sql, params, new RezagadosTramitesListaRowMapper());
	}

	public Map<String, Object> insertarLoteImpresion(
			String descripcion,
			int idDistrito,
			LocalDate fechaRegistro,
			String usuarioRegistro,
			long estado,
			int codSieUe,
			int idDepartamento,
			int cantidad,
			int generado
		) {

		String sql = """
				insert into operativo.lotes_impresion(
				descripcion,
				id_distrito,
				fecha_registro,
				usuario_registro,
				estado,
				cod_sie_ue,
				id_departamento,
				cantidad,
				generado
				)values(
				:descripcion,
				:idDistrito,
				:fechaRegistro,
				:usuarioRegistro,
				:estado,
				:codSieUe,
				:idDepartamento,
				:cantidad,
				:generado
				) returning
				id_lote,
				descripcion,
				id_distrito,
				fecha_registro,
				usuario_registro,
				estado,
				cod_sie_ue,
				id_departamento,
				cantidad,
				generado
				""";

		// Usamos un Map para pasar los parámetros nombrados de forma segura
		Map<String, Object> parametros = Map.of(
			"descripcion", descripcion,
			"idDistrito", idDistrito,
			"fechaRegistro", fechaRegistro,
			"usuarioRegistro", usuarioRegistro,
			"estado", estado,
			"codSieUe", codSieUe,
			"idDepartamento", idDepartamento,
			"cantidad", cantidad,
			"generado", generado
		);

		return jdbc.queryForMap(sql, parametros);
	}

	public Map<String, Object> datosDiplomaEstudiante(String codigoRude) {
		String sql = """
			select
			(
				select serie 
				from operativo.next_serie_secuencias(ue.departamento_abreviacion, cast(extract(year from now()) as smallint))
			) as serie,
			ue.nombre_departamento as departamento,
			ue.cod_distrito as distrito,
			ue.cod_ue_id as codigoRue,
			e.paralelo as paralelo,
			e.codigo_rude as codigoRude,
			case when t.tipo_tramite ='1' then 'Humanidades' else 'Otro' end as especialidad, 
			e.nombre ||' '|| e.ap_paterno ||' '|| e.ap_materno as nombreCompleto,
			e.localidad as lugarNacimiento,
			to_char(e.fecha_nacimiento, 'DD Mon YYYY') as fechaNacimiento,
			ue.nombre_departamento  as ciudadEmision,
			to_char(now(), 'DD') as diaEmision,
			to_char(now(), 'TMMonth')||' '||to_char(now(), 'YYYY') as mesAnioEmision,
			'' as codigoBarras2,
			(
				select p1.nombres ||' '|| p1.primer_apellido ||' '|| p1.segundo_apellido
				from usuarios.roles r1
				join usuarios.usuarios_roles ur1 on ur1.id_rol = r1.id
				join usuarios.usuarios u1 on ur1.id_usuario = u1.id
				join usuarios.personas p1 on u1.id_persona = p1.id
				where u1._estado ='ACTIVO'
				and r1._estado ='ACTIVO'
				and r1.id = 38
				and p1.id_departamento = ue.id_departamento
				order by p1.id desc limit 1
			) as firma1,
			'Director Departamental' as cargo1,
			t.id_tramite as idTramite,
			(select file_path from operativo.diploma_documentos ed where ed.tipo_documento ='FOTOGRAFIA' and ed.codigo_rude =e.codigo_rude) as fotoPath
			from operativo.tramites t
			join operativo.vw_estudiantes_diploma_documento_6to e on e.codigo_rude = t.codigo_rude
			join sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ue on ue.cod_ue_id = e.cod_ue_id
			where t.tipo_tramite = '1'
			and e.codigo_rude = :codigoRude;
		""";
		Map<String, Object> paramMap = Map.of("codigoRude", codigoRude);
		return jdbc.queryForMap(sql, paramMap);
	}

	public List<Map<String, Object>> datosEstudianteDiplomaFirmaDepartamental(int codigoDistrito, String codigoRude) {
		String sql = """
			select
			distinct d.url_diploma_generado as diploma_generado,
			cast(li.id_lote as bigint) as id_lote,
			t.codigo_rude as codigo_rude
			from operativo.diplomas d
			join operativo.lotes_impresion li on d.lote_impresion = li.id_lote
			join sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ue on ue.cod_distrito = li.id_distrito
			join operativo.tramites t on t.id_tramite = d.id_tramite
			where ue.cod_distrito = :idDistrito and t.codigo_rude = :codigoRude
		""";
		Map<String, Object> paramMap = Map.of(
			"idDistrito", codigoDistrito,
			"codigoRude", codigoRude
		);
		return jdbc.queryForList(sql, paramMap);
	}

	public Map<String, Object> datosEstudianteDiplomaFirmado(String codigoRude) {
		String sql = """
			select t.codigo_rude as codigo_rude, d.url_diploma_firmado as url_diploma_firmado, d.url_diploma_generado as diploma_generado
			from operativo.tramites t
			inner join operativo.diplomas d on t.id_tramite = d.id_tramite
			where t.codigo_rude = :codigoRude
			order by d.id_diploma desc
			limit 1
		""";
		Map<String, Object> paramMap = Map.of(
			"codigoRude", codigoRude
		);
		return jdbc.queryForMap(sql, paramMap);
	}
}
