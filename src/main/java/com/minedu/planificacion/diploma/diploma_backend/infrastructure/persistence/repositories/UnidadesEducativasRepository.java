package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionUnidadEducativaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ListaDocumentosEstudiantesPorRueDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaAvanceDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaEstadisticaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaEstudiantesDeclaracionJuradaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.totalEstudiantesByParaleloDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.ViewUnidadesEducativasEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.InformacionEstudianteProjection;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.UnidadEducativaProjection;

@Repository
public interface UnidadesEducativasRepository extends JpaRepository<ViewUnidadesEducativasEntity, Long> {

	@Query(value = """
				select
				ueupp.cod_ue_id as codigo_rue,
				ueupp.desc_ue as nombre,
				ueupp.cod_distrito as id_distrito,
				dis.nombre_distrito as distrito,
				ueupp.id_departamento as id_departamento,
				ueupp.nombre_departamento as departamento
				from sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ueupp
				inner join sie_fdw.vw_distritos dis on ueupp.cod_distrito = dis.id_distrito
				where ueupp.cod_ue_id = :codigoRue
			""", nativeQuery = true)
	InformacionUnidadEducativaDto obtenerUnidadEducativaPorCodigoRue(@Param("codigoRue") int codigoRue);

	@Query(value = """
			SELECT DISTINCT ue.cod_ue_id AS rueUnidadEducativa, ue.desc_ue AS nombre
			FROM sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ue
			WHERE ue.persona_id = :idPersona
			""", nativeQuery = true)
	List<UnidadEducativaProjection> findByPersonaId(@Param("idPersona") Long idPersona);

	@Query(value = """
			SELECT count(*) as total
			FROM operativo.vw_estudiantes_diploma_documento_6to e
			WHERE e.cod_ue_id = :codigoRue
			AND e.paralelo = :paralelo
			AND e.estado_matricula = 'EFECTIVO'
			AND CONCAT(e.codigo_rude, ' ', e.nombre, ' ', e.ap_paterno, ' ', e.ap_materno, ' ', coalesce(e.cedula, ''))
			ILIKE CONCAT('%', :search, '%')
			""", nativeQuery = true)
	totalEstudiantesByParaleloDto totalEstudiantesByUnidadYParalelo(@Param("codigoRue") int codigoRue,
			@Param("paralelo") String paralelo, @Param("search") String search);

	@Query(value = """
			SELECT *
			FROM operativo.vw_estudiantes_diploma_documento_6to e
			WHERE e.cod_ue_id = :codigoRue
			AND e.estado_matricula = 'EFECTIVO'
			AND e.paralelo = :paralelo
			AND CONCAT(e.codigo_rude, ' ', e.nombre, ' ', e.ap_paterno, ' ', e.ap_materno, ' ', coalesce(e.cedula, ''))
			ILIKE CONCAT('%', :search, '%')
			ORDER BY e.ap_paterno ASC, e.ap_materno ASC, e.nombre ASC
			LIMIT :limit offset :offset
			""", nativeQuery = true)
	List<InformacionEstudianteProjection> findEstudiantesByUnidadYParaleloFiltrado(@Param("codigoRue") int codigoRue,
			@Param("paralelo") String paralelo, @Param("limit") Integer limit, @Param("offset") Integer offset,
			@Param("search") String search);

	@Query(value = """
			    SELECT e.cod_ue_id as id_unidad_educativa,
			    e.nombre_unidad_educativa as nombre_unidad_educativa,
			    e.cod_ue_id as rue,
			    e.codigo_rude as codigo_rude,
			    e.cedula as ci,
			    e.nombre as nombre,
			    e.ap_paterno as paterno,
			    e.ap_materno as materno
			    FROM operativo.vw_estudiantes_diploma_documento_6to e
			    WHERE e.cod_ue_id = :codigoRue AND e.estado_matricula = 'EFECTIVO'
			""", nativeQuery = true)
	List<UnidadEducativaEstudiantesDeclaracionJuradaDto> listaEstudiantesDeclaracionJurada(
			@Param("codigoRue") int codigoRue);

	@Query(value = """
		select
		e.codigo_rude as codigorude,
		e.ap_paterno as appaterno,
		e.ap_materno as apmaterno,
		e.nombre as nombre,
		e.fecha_nacimiento as fechanacimiento,
		e.genero as genero,
		e.cedula as cedula,
		'' as getcedulacomplemento,
		e.dni as dni,
		e.paralelo as paralelo,
		e.estado_matricula as estadomatricula,
		e.archivo_foto_digital as archivofotodigital,
		e.archivo_foto_digital_estado as archivofotodigitalestado,
		e.archivo_declaracion_jurada as archivodeclaracionjurada,
		e.archivo_declaracion_jurada_estado as archivodeclaracionjuradaestado,
		e.archivo_declaracion_jurada_firmada as archivodeclaracionjuradafirmada,
		e.archivo_declaracion_jurada_firmada_estado as archivodeclaracionjuradafirmadaestado,
		e.cod_ue_id as codigorue,
		e.nombre_unidad_educativa as nombreunidadeducativa,
		e.codigo_departamento as codigodepartamento,
		e.nombre_departamento as nombredepartamento,
		e.codigo_distrito as codigodistrito,
		e.nombre_distrito as nombredistrito,
		e.provincia as nombreprovincia,
		e.localidad as nombrelocalidad,
		e.pais as pais,
		e.localidad as lugarnacimiento,
		e.empareja_sereci as contrastacionsereci
		from operativo.vw_estudiantes_diploma_documento_6to e
		where e.codigo_distrito = :idDistrito
		and e.estado_matricula = :estadoMatricula 
		and e.archivo_foto_digital_estado = true
		and e.archivo_declaracion_jurada_firmada_estado = true
		order by e.cod_ue_id asc, e.ap_paterno asc, e.ap_materno asc, e.nombre asc
	""", nativeQuery = true)
	List<InformacionEstudianteProjection> obtenerEstudiantesPorDistrito(@Param("idDistrito") int idDistrito, @Param("estadoMatricula") String estadoMatricula);

	@Query(value = """
			SELECT e.codigo_rude as codigo_rude,
			       e.archivo_declaracion_jurada as filepath
			FROM operativo.vw_estudiantes_diploma_documento_6to e
			WHERE e.cod_ue_id = :codigoRue
			AND e.paralelo = :paralelo
			AND e.codigo_rude = :rude
			AND e.archivo_declaracion_jurada_estado = true
			AND e.estado_matricula = 'EFECTIVO'
			""", nativeQuery = true)
	List<ListaDocumentosEstudiantesPorRueDto> listaDocumentosEstudiantesPorRude(@Param("codigoRue") int codigoRue,
			@Param("paralelo") String paralelo, @Param("rude") String rude);

	@Query(value = """
			SELECT e.codigo_rude as codigo_rude, e.archivo_declaracion_jurada as filepath
			FROM operativo.vw_estudiantes_diploma_documento_6to e
			WHERE e.cod_ue_id = :codigoRue
			AND e.paralelo = :paralelo
			AND e.archivo_declaracion_jurada_estado = true
			AND e.estado_matricula = 'EFECTIVO'
			         ORDER BY e.ap_paterno ASC, e.ap_materno ASC, e.nombre ASC
			""", nativeQuery = true)
	List<ListaDocumentosEstudiantesPorRueDto> listaDocumentosEstudiantesPorRue(@Param("codigoRue") int codigoRue,
			@Param("paralelo") String paralelo);

	@Query(value = """
			SELECT COUNT(DISTINCT e.codigo_rude) AS estudiantes_inscritos,
			       COUNT(DISTINCT e.codigo_rude) FILTER (WHERE e.estado_tramite = 'C') AS total_estudiantes_requisitos_completos,
			       COUNT(DISTINCT e.codigo_rude) FILTER (WHERE e.estado_tramite = 'P') AS total_estudiantes_requisitos_pendientes,
			       COUNT(DISTINCT e.codigo_rude) FILTER (WHERE e.estado_tramite IN ('O','B')) AS total_estudiantes_observados,
			       COUNT(DISTINCT e.codigo_rude) FILTER (WHERE e.estado_tramite = 'A') AS total_tramites_aprobados
			FROM operativo.vw_estudiantes_diploma_documento_6to e
			WHERE e.cod_ue_id = :codigoRue
			""", nativeQuery = true)
	UnidadEducativaEstadisticaDto obtenerEstadisticas(@Param("codigoRue") int codigoRue);

	@Query(value = """
			SELECT
			    e.cod_ue_id AS idUnidadEducativa,
			    e.nombre_unidad_educativa AS nombreUnidadEducativa,
			    e.cod_ue_id AS codSieUe,

			    COUNT(DISTINCT e.codigo_rude) AS totalEstudiantes,

			    COUNT(DISTINCT e.codigo_rude) FILTER (
			        WHERE e.estado_tramite IN ('JL', 'ER', 'VA')
			    ) AS enviadosJefeLegalizaciones,

			    COUNT(DISTINCT e.codigo_rude) FILTER (
			        WHERE e.estado_tramite IN ('OD', 'FR')
			    ) AS observados,

			    COUNT(DISTINCT e.codigo_rude) FILTER (
			        WHERE e.estado_tramite = 'RZ'
			    ) AS rezagados

			FROM operativo.vw_estudiantes_diploma_documento_6to e

			WHERE e.codigo_distrito = :idDistrito
			  AND e.estado_matricula = 'EFECTIVO'

			GROUP BY e.cod_ue_id, e.nombre_unidad_educativa
			ORDER BY e.nombre_unidad_educativa;
			""", nativeQuery = true)
	List<UnidadEducativaAvanceDto> listarAvancePorDistrito(@Param("idDistrito") int idDistrito);

	@Query(value = """
			SELECT *
			FROM operativo.vw_estudiantes_diploma_documento_6to e
			WHERE e.cod_ue_id = :codigoRue
			AND e.estado_matricula = 'EFECTIVO'
			         ORDER BY e.paralelo ASC, e.ap_paterno ASC, e.ap_materno ASC, e.nombre ASC

			""", nativeQuery = true)
	List<InformacionEstudianteProjection> obtenerEstudiantes(@Param("codigoRue") int codigoRue);

	@Query(value = """
			SELECT DISTINCT ON (e.cod_ue_id)
			       e.cod_ue_id AS codigoRue,
			       e.nombre_unidad_educativa AS nombre
			FROM operativo.vw_estudiantes_diploma_documento_6to e
			WHERE e.estado_matricula = 'EFECTIVO'
			ORDER BY e.cod_ue_id, e.codigo_rude
			""", nativeQuery = true)
	List<UnidadEducativaDto> obtenerTodasLasUnidadesEducativas();
}
