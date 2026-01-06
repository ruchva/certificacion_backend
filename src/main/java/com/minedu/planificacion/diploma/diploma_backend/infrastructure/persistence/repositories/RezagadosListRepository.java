package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.EstudiantesDiplomaDocumentoDto;
import com.minedu.planificacion.diploma.diploma_backend.helpers.BandejaStringToList;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.TodosEstudiantesDiplomaDocumentoRowMapper;

@Repository
public class RezagadosListRepository {
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public RezagadosListRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
		this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
	}
    private final String sqlRawSelect = """
			select
			e.codigo_rude as codigo_rude,
			e.cod_ue_id as cod_ue_id,
			e.cod_ue_id as codigo_rue,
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
		Integer codigoRue,
		Integer codigoDepartamento,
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

		String sqlRueDistrito = "";
		if (codigoRue != null) {
			sqlRueDistrito = String.format("e.cod_ue_id = %s", codigoRue);
		} else if (codigoDepartamento != null) {
			sqlRueDistrito = String.format("e.codigo_departamento = %s", codigoDepartamento);
		}

		String sql = String.format("""
			%s
			FROM operativo.vw_estudiantes_diploma_documento_6to e
			WHERE 
			%s
			%s
			%s
			%s
			%s
			%s
			and e.es_rezagado = :esRezagado
            ORDER BY e.%s %s
			LIMIT :limit offset :offset
			""",
            sqlRawSelect,
			sqlRueDistrito,
			paralelo != null ? String.format("AND e.paralelo = '%s'", paralelo) : "",
			busqueda != null ? String.format("AND e.%s ilike concat('%%', :busqueda, '%%')", busquedaTipo != null ? busquedaTipo : "nombre") : "",
			estadoMatriculaSql.length() > 0 ? String.format("AND e.estado_matricula ILIKE ANY (ARRAY[%s]::text[])", estadoMatriculaSql) : "",
			estadosSql.length() > 0 ? String.format("AND e.estado_tramite IN (%s)", estadosSql) : "",
			gestion != null ? String.format("AND e.gestion = %s", gestion) : "",
            column,
			order
		);

        System.out.println(sql);
        System.out.println(sql);

		MapSqlParameterSource params = new MapSqlParameterSource()
				.addValue("codigoRue", codigoRue)
				.addValue("busqueda", busqueda)
				.addValue("esRezagado", esRezagado)
				.addValue("limit", limit)
				.addValue("offset", offset);

		return namedParameterJdbcTemplate.query(sql, params, new TodosEstudiantesDiplomaDocumentoRowMapper());
	}    
}
