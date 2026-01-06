package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;


import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObtenerEstadisticasAdministradorDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObtenerEstadisticasDirectorUnidadEducativaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObtenerEstadisticasTecnicoDistritalDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObtenerEstadisticasTecnicoLegalizacionDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.ObtenerEstadisticasAdministradorRowMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.ObtenerEstadisticasDirectorUnidadEducativaRowMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.ObtenerEstadisticasTecnicoDistritalRowMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.ObtenerEstadisticasTecnicoLegalizacionRowMapper;

@Repository
public class EstadisticasDatosRepository {
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public EstadisticasDatosRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
		this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
	}

    public ObtenerEstadisticasDirectorUnidadEducativaDto obtenerEstadisticasDirectorUnidadEducativa(Long codigoRue) {
		String sql = """
            SELECT (
                SELECT COUNT(DISTINCT est.codigo_rude) AS total_estudiantes_inscritos
                FROM operativo.vw_estudiantes_diploma_documento_6to est
                WHERE est.cod_ue_id = :codigoRue AND est.estado_matricula = 'EFECTIVO'
            ) AS total_estudiantes_inscritos, (
                SELECT COUNT(*) AS total_estudiantes_completos
                FROM operativo.vw_estudiantes_diploma_documento_6to est
                WHERE est.cod_ue_id = :codigoRue AND est.estado_matricula = 'EFECTIVO' AND est.archivo_foto_digital_estado IS TRUE AND est.archivo_declaracion_jurada_firmada_estado IS TRUE
            ) AS total_estudiantes_completos, (
                SELECT COUNT(*) AS total_estudiantes_pendientes
                FROM operativo.vw_estudiantes_diploma_documento_6to est
                WHERE est.cod_ue_id = :codigoRue AND est.estado_matricula = 'EFECTIVO' AND (est.archivo_foto_digital_estado = FALSE OR est.archivo_declaracion_jurada_firmada_estado = FALSE)
            ) AS total_estudiantes_pendientes, (
                SELECT COUNT(*) AS total_estudiantes_observados
                FROM operativo.vw_estudiantes_diploma_documento_6to est
                WHERE est.cod_ue_id = :codigoRue AND est.estado_matricula = 'EFECTIVO' AND est.estado_tramite = 'OD'
            ) AS total_estudiantes_observados, (
                SELECT COUNT(*) AS total_correcciones
                FROM (
                    SELECT e.codigo_rude, COUNT(*) AS counts
                    FROM operativo.vw_estudiantes_diploma_documento_6to e
                    INNER JOIN operativo.tramites_historial th ON e.codigo_rude = th.codigo_rude
                    WHERE e.cod_ue_id = :codigoRue AND th.estado = 'TL' AND th.datos_anteriores->>'estado' = 'OD'
                    GROUP BY e.codigo_rude
                )
            ) AS total_correcciones, (
                SELECT COUNT(*) AS total_generacion
                FROM operativo.vw_estudiantes_diploma_documento_6to edd
                INNER JOIN operativo.tramites t ON edd.codigo_rude = t.codigo_rude
                INNER JOIN operativo.diplomas d ON t.id_tramite = d.id_tramite
                WHERE edd.cod_ue_id = :codigoRue
            ) AS total_generacion, (
                SELECT COUNT(*) AS total_revision
                FROM (
                    SELECT e.codigo_rude, COUNT(*) AS counts
                    FROM operativo.vw_estudiantes_diploma_documento_6to e
                    INNER JOIN operativo.tramites_historial th ON e.codigo_rude = th.codigo_rude
                    WHERE e.cod_ue_id = :codigoRue AND th.estado = 'JL'
                    GROUP BY e.codigo_rude
                )
            ) AS total_revision, (
                SELECT COUNT(*) AS total_derivados
                FROM (
                    SELECT e.codigo_rude, COUNT(*)
                    FROM operativo.vw_estudiantes_diploma_documento_6to e
                    INNER JOIN operativo.tramites_historial th ON e.codigo_rude = th.codigo_rude
                    WHERE e.cod_ue_id = :codigoRue AND th.estado = 'TL'
                    GROUP BY e.codigo_rude
                )
            ) AS total_derivados
        """;

		MapSqlParameterSource params = new MapSqlParameterSource().addValue("codigoRue", codigoRue);

		return namedParameterJdbcTemplate.queryForObject(sql, params, new ObtenerEstadisticasDirectorUnidadEducativaRowMapper());
	}

    public ObtenerEstadisticasTecnicoDistritalDto obtenerEstadisticasTecnicoDistrital(Long idDistrito) {
		String sql = """
            SELECT (
                SELECT COUNT(DISTINCT est.codigo_rude) AS total_estudiantes_inscritos
                FROM operativo.vw_estudiantes_diploma_documento_6to est
                WHERE est.estado_matricula = 'EFECTIVO'
                AND est.codigo_distrito = :idDistrito
            ) AS total_estudiantes_inscritos, (
                SELECT COUNT(*) AS total_fotografia
                FROM operativo.vw_estudiantes_diploma_documento_6to est
                INNER JOIN operativo.diploma_documentos doc ON est.codigo_rude = doc.codigo_rude
                WHERE doc.tipo_documento = 'FOTOGRAFIA'
                AND est.estado_matricula = 'EFECTIVO'
                AND est.codigo_distrito = :idDistrito
            ) AS total_fotografia, (
                SELECT COUNT(*) AS total_declaracion_jurada
                FROM operativo.vw_estudiantes_diploma_documento_6to est
                INNER JOIN operativo.diploma_documentos doc ON est.codigo_rude = doc.codigo_rude
                WHERE doc.tipo_documento = 'DECLARACION_JURADA_FIRMADA'
                AND est.estado_matricula = 'EFECTIVO'
                AND est.codigo_distrito = :idDistrito
            ) AS total_declaracion_jurada, (
                SELECT COUNT(*) AS total_declaracion_jurada_directores
                FROM (
                    SELECT dd.id_documento AS id_documento, COUNT(*) AS counts
                    FROM sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ueupp
                    INNER JOIN operativo.diploma_documentos dd ON ueupp.usuario_id = dd.id_usuario
                    WHERE ueupp.cod_distrito = :idDistrito
                    GROUP BY dd.id_documento
                )
            ) AS total_declaracion_jurada_directores, (
                SELECT COUNT(*) AS total_correcciones
                FROM (
                    SELECT veddt.codigo_rude, COUNT(*) AS counts
                    FROM operativo.vw_estudiantes_diploma_documento_6to veddt
                    INNER JOIN operativo.tramites_historial th ON veddt.codigo_rude = th.codigo_rude
                    WHERE veddt.codigo_distrito = :idDistrito AND th.estado = 'TL' AND th.datos_anteriores->>'estado' = 'OD'
                    GROUP BY veddt.codigo_rude
                )
            ) AS total_correcciones, (
                SELECT COUNT(*) AS total_revision
                FROM (
                    SELECT veddt.codigo_rude, COUNT(*) AS counts
                    FROM operativo.vw_estudiantes_diploma_documento_6to veddt
                    INNER JOIN operativo.tramites_historial th ON veddt.codigo_rude = th.codigo_rude
                    WHERE veddt.codigo_distrito = :idDistrito AND th.estado = 'JL'
                    GROUP BY veddt.codigo_rude
                )
            ) AS total_revision, (
                SELECT COUNT(*) AS total_generacion
                FROM operativo.vw_estudiantes_diploma_documento_6to edd
                INNER JOIN operativo.tramites t ON edd.codigo_rude = t.codigo_rude
                INNER JOIN operativo.diplomas d ON t.id_tramite = d.id_tramite
                WHERE edd.codigo_distrito = :idDistrito
            ) AS total_generacion, (
                SELECT 0 AS total_entrega
            ) AS total_entrega
        """;

		MapSqlParameterSource params = new MapSqlParameterSource().addValue("idDistrito", idDistrito);

		return namedParameterJdbcTemplate.queryForObject(sql, params, new ObtenerEstadisticasTecnicoDistritalRowMapper());
	}

    public ObtenerEstadisticasTecnicoLegalizacionDto obtenerEstadisticasTecnicoLegalizacion(Long idDepartamento) {
		String sql = """
            SELECT (
                SELECT count(distinct est.codigo_rude) AS total_estudiantes_inscritos
                FROM operativo.vw_estudiantes_diploma_documento_6to est
                WHERE est.estado_matricula = 'EFECTIVO'
                AND est.codigo_departamento = :idDepartamento
            ) AS total_estudiantes_inscritos, (
                SELECT count(*) AS total_fotografia
                FROM operativo.vw_estudiantes_diploma_documento_6to est
                INNER JOIN operativo.diploma_documentos doc ON est.codigo_rude = doc.codigo_rude
                WHERE doc.tipo_documento = 'FOTOGRAFIA'
                AND est.estado_matricula = 'EFECTIVO'
                AND est.codigo_departamento = :idDepartamento
            ) AS total_fotografia, (
                SELECT count(*) AS total_declaracion_jurada
                FROM operativo.vw_estudiantes_diploma_documento_6to est
                INNER JOIN operativo.diploma_documentos doc ON est.codigo_rude = doc.codigo_rude
                WHERE doc.tipo_documento = 'DECLARACION_JURADA_FIRMADA'
                AND est.estado_matricula = 'EFECTIVO'
                AND est.codigo_departamento = :idDepartamento
            ) AS total_declaracion_jurada, (
                SELECT count(*) AS total_declaracion_jurada_directores
                FROM (
                    SELECT dd.id_documento AS id_documento, count(*) AS counts
                    FROM sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ueupp
                    INNER JOIN operativo.diploma_documentos dd ON ueupp.usuario_id = dd.id_usuario
                    WHERE ueupp.id_departamento = :idDepartamento
                    GROUP BY dd.id_documento
                )
            ) AS total_declaracion_jurada_directores, (
                SELECT count(*) AS total_correcciones
                FROM (
                    SELECT veddt.codigo_rude, count(*) AS counts
                    FROM operativo.vw_estudiantes_diploma_documento_6to veddt
                    INNER JOIN operativo.tramites_historial th ON veddt.codigo_rude = th.codigo_rude
                    WHERE veddt.codigo_departamento = :idDepartamento AND th.estado = 'TL' AND th.datos_anteriores->>'estado' = 'OD'
                    GROUP BY veddt.codigo_rude
                )
            ) AS total_correcciones, (
                SELECT count(*) AS total_revision
                FROM (
                    SELECT veddt.codigo_rude, count(*) AS counts
                    FROM operativo.vw_estudiantes_diploma_documento_6to veddt
                    INNER JOIN operativo.tramites_historial th ON veddt.codigo_rude = th.codigo_rude
                    WHERE veddt.codigo_departamento = :idDepartamento AND th.estado = 'JL'
                    GROUP BY veddt.codigo_rude
                )
            ) AS total_revision, (
                SELECT count(*) AS total_generacion
                FROM operativo.vw_estudiantes_diploma_documento_6to edd
                INNER JOIN operativo.tramites t ON edd.codigo_rude = t.codigo_rude
                INNER JOIN operativo.diplomas d ON t.id_tramite = d.id_tramite
                WHERE edd.codigo_departamento = :idDepartamento
            ) AS total_generacion, (
                SELECT 0 AS total_entrega
            ) AS total_entrega
        """;

		MapSqlParameterSource params = new MapSqlParameterSource().addValue("idDepartamento", idDepartamento);

		return namedParameterJdbcTemplate.queryForObject(sql, params, new ObtenerEstadisticasTecnicoLegalizacionRowMapper());
	}

    public ObtenerEstadisticasAdministradorDto obtenerEstadisticasAdministrador() {
		String sql = """
            SELECT (
                SELECT count(distinct est.codigo_rude) as total_estudiantes_inscritos
                FROM operativo.vw_estudiantes_diploma_documento_6to est
                WHERE est.estado_matricula = 'EFECTIVO'
            ) as total_estudiantes_inscritos, (
                SELECT count(*) as total_fotografia
                FROM operativo.vw_estudiantes_diploma_documento_6to est
                INNER JOIN operativo.diploma_documentos doc ON est.codigo_rude = doc.codigo_rude
                WHERE doc.tipo_documento = 'FOTOGRAFIA' AND est.estado_matricula = 'EFECTIVO'
            ) as total_fotografia, (
                SELECT count(*) as total_declaracion_jurada
                FROM operativo.vw_estudiantes_diploma_documento_6to est
                INNER JOIN operativo.diploma_documentos doc ON est.codigo_rude = doc.codigo_rude
                WHERE doc.tipo_documento = 'DECLARACION_JURADA_FIRMADA' AND est.estado_matricula = 'EFECTIVO'
            ) as total_declaracion_jurada, (
                SELECT count(*) as total_declaracion_jurada_directores
                FROM (
                    SELECT dd.id_documento as id_documento, count(*) as counts
                    FROM sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ueupp
                    INNER JOIN operativo.diploma_documentos dd ON ueupp.usuario_id = dd.id_usuario
                    GROUP BY dd.id_documento
                )
            ) AS total_declaracion_jurada_directores, (
                SELECT count(*) as total_correcciones
                FROM (
                    SELECT veddt.codigo_rude, count(*) as counts
                    FROM operativo.vw_estudiantes_diploma_documento_6to veddt
                    INNER JOIN operativo.tramites_historial th ON veddt.codigo_rude = th.codigo_rude
                    WHERE th.estado = 'TL' AND th.datos_anteriores->>'estado' = 'OD'
                    GROUP BY veddt.codigo_rude
                )
            ) AS total_correcciones, (
                SELECT count(*) AS total_revision
                FROM (
                    SELECT veddt.codigo_rude, count(*) AS counts
                    FROM operativo.vw_estudiantes_diploma_documento_6to veddt
                    INNER JOIN operativo.tramites_historial th ON veddt.codigo_rude = th.codigo_rude
                    WHERE th.estado = 'JL'
                    GROUP BY veddt.codigo_rude
                )
            ) AS total_revision, (
                SELECT count(*) AS total_generacion
                FROM operativo.vw_estudiantes_diploma_documento_6to edd
                INNER JOIN operativo.tramites t ON edd.codigo_rude = t.codigo_rude
                INNER JOIN operativo.diplomas d ON t.id_tramite = d.id_tramite
            ) AS total_generacion, (
                SELECT 0 AS total_entrega
            ) AS total_entrega
        """;

        MapSqlParameterSource emptyParams = new MapSqlParameterSource();

        return namedParameterJdbcTemplate.queryForObject(sql, emptyParams, new ObtenerEstadisticasAdministradorRowMapper());
	}
}
