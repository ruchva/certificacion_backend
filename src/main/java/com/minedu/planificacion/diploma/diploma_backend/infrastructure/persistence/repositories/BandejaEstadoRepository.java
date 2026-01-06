package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.CountEstudianteCodigoRudeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ListRudeEstudianteCodigoRueAndParaleloDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.ViewEstudiantesEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.InformacionEstudianteProjection;

@Repository
public interface BandejaEstadoRepository extends JpaRepository<ViewEstudiantesEntity, String> {
    @Query(value = """
            SELECT * FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.cod_ue_id = :codigoRue
            AND e.paralelo = :paralelo
            AND e.nombre ilike concat('%', :busqueda, '%')
            AND e.estado_matricula ILIKE ANY (ARRAY[:estadoMatricula]::text[])
            AND e.estado_tramite IN (:estados)
            ORDER BY e.ap_paterno ASC, e.ap_materno ASC, e.nombre ASC
            LIMIT :limit offset :offset
            """, nativeQuery = true)
    List<InformacionEstudianteProjection> listEstudianteEstadoAndCodigoRueAndParaleloAndBusqueda(
            @Param("estados") String[] estados,
            @Param("codigoRue") int codigoRue,
            @Param("paralelo") String paralelo,
            @Param("busqueda") String busqueda,
            @Param("limit") Integer limit,
            @Param("offset") Integer offset,
            @Param("estadoMatricula") String[] estadoMatricula);

    @Query(value = """
            SELECT *, e.cod_ue_id as codigo_rue
              FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.cod_ue_id = :codigoRue
            AND e.paralelo = :paralelo
            AND e.estado_matricula ILIKE ANY (ARRAY[:estadoMatricula]::text[])
            AND e.estado_tramite IN (:estados)
            ORDER BY e.ap_paterno ASC, e.ap_materno ASC, e.nombre ASC
            LIMIT :limit offset :offset
            """, nativeQuery = true)
    List<InformacionEstudianteProjection> listEstudianteEstadoAndCodigoRueAndParalelo(
            @Param("estados") String[] estados,
            @Param("codigoRue") int codigoRue,
            @Param("paralelo") String paralelo,
            @Param("limit") Integer limit,
            @Param("offset") Integer offset,
            @Param("estadoMatricula") String[] estadoMatricula);

    @Query(value = """
            SELECT * FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.cod_ue_id = :codigoRue
            AND e.estado_matricula ILIKE ANY (ARRAY[:estadoMatricula]::text[])
            AND e.estado_tramite IN (:estados)
            ORDER BY paralelo ASC, e.ap_paterno ASC, e.ap_materno ASC, e.nombre ASC
            LIMIT :limit offset :offset
            """, nativeQuery = true)
    List<InformacionEstudianteProjection> listEstudianteEstadoAndCodigoRue(
            @Param("estados") String[] estados,
            @Param("codigoRue") int codigoRue,
            @Param("limit") Integer limit,
            @Param("offset") Integer offset,
            @Param("estadoMatricula") String[] estadoMatricula);

    @Query(value = """
            SELECT * FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.estado_matricula ILIKE ANY (ARRAY[:estadoMatricula])
            AND e.estado_tramite IN (:estados)
            ORDER BY e.ap_paterno ASC, e.ap_materno ASC, e.nombre ASC
            LIMIT :limit offset :offset
            """, nativeQuery = true)
    List<InformacionEstudianteProjection> listEstudianteEstado(
            @Param("estados") String[] estados,
            @Param("limit") Integer limit,
            @Param("offset") Integer offset,
            @Param("estadoMatricula") String[] estadoMatricula);

    @Query(value = """
            SELECT * FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.cod_ue_id = :codigoRue
            AND e.nombre ilike concat('%', :busqueda, '%')
            AND e.estado_matricula ILIKE ANY (ARRAY[:estadoMatricula]::text[])
            AND e.estado_tramite IN (:estados)
            ORDER BY e.ap_paterno ASC, e.ap_materno ASC, e.nombre ASC
            LIMIT :limit offset :offset
            """, nativeQuery = true)
    List<InformacionEstudianteProjection> listEstudianteEstadoAndCodigoRueAndBusqueda(
            @Param("estados") String[] estados,
            @Param("codigoRue") int codigoRue,
            @Param("busqueda") String busqueda,
            @Param("limit") Integer limit,
            @Param("offset") Integer offset,
            @Param("estadoMatricula") String[] estadoMatricula);

    @Query(value = """
            SELECT * FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.nombre ilike concat('%', :busqueda, '%')
            AND e.estado_matricula ILIKE ANY (ARRAY[:estadoMatricula]::text[])
            AND e.estado_tramite IN (:estados)
            ORDER BY e.ap_paterno ASC, e.ap_materno ASC, e.nombre ASC
            LIMIT :limit offset :offset
            """, nativeQuery = true)
    List<InformacionEstudianteProjection> listEstudianteEstadoAndBusqueda(
            @Param("estados") String[] estados,
            @Param("busqueda") String busqueda,
            @Param("limit") Integer limit,
            @Param("offset") Integer offset,
            @Param("estadoMatricula") String[] estadoMatricula);

    @Query(value = """
            SELECT COUNT(*) as total
            FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.cod_ue_id = :codigoRue
            AND e.paralelo = :paralelo
            AND e.nombre ilike concat('%', :busqueda, '%')
            AND e.estado_matricula ILIKE ANY (ARRAY[:estadoMatricula]::text[])
            AND e.estado_tramite IN (:estados)
            """, nativeQuery = true)
    CountEstudianteCodigoRudeDto countEstudianteEstadoAndCodigoRueAndParaleloAndBusqueda(
            @Param("estados") String[] estados,
            @Param("codigoRue") int codigoRue,
            @Param("paralelo") String paralelo,
            @Param("busqueda") String busqueda,
            @Param("estadoMatricula") String[] estadoMatricula);

    @Query(value = """
            SELECT COUNT(*) as total
            FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.cod_ue_id = :codigoRue
            AND e.paralelo = :paralelo
            AND e.estado_matricula ILIKE ANY (ARRAY[:estadoMatricula]::text[])
            AND e.estado_tramite IN (:estados)
            """, nativeQuery = true)
    CountEstudianteCodigoRudeDto countEstudianteEstadoAndCodigoRueAndParalelo(
            @Param("estados") String[] estados,
            @Param("codigoRue") int codigoRue,
            @Param("paralelo") String paralelo,
            @Param("estadoMatricula") String[] estadoMatricula);

    @Query(value = """
            SELECT COUNT(*) as total
            FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.cod_ue_id = :codigoRue
            AND e.estado_matricula ILIKE ANY (ARRAY[:estadoMatricula]::text[])
            AND e.estado_tramite IN (:estados)
            """, nativeQuery = true)
    CountEstudianteCodigoRudeDto countEstudianteEstadoAndCodigoRue(
            @Param("estados") String[] estados,
            @Param("codigoRue") int codigoRue,
            @Param("estadoMatricula") String[] estadoMatricula);

    @Query(value = """
            SELECT COUNT(*) as total
            FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.estado_matricula ILIKE ANY (ARRAY[:estadoMatricula])
            AND e.estado_tramite IN (:estados)
            """, nativeQuery = true)
    CountEstudianteCodigoRudeDto countEstudianteEstado(
            @Param("estados") String[] estados,
            @Param("estadoMatricula") String[] estadoMatricula);

    @Query(value = """
            SELECT COUNT(*) as total
            FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.cod_ue_id = :codigoRue
            AND e.nombre ilike concat('%', :busqueda, '%')
            AND e.estado_matricula ILIKE ANY (ARRAY[:estadoMatricula]::text[])
            AND e.estado_tramite IN (:estados)
            """, nativeQuery = true)
    CountEstudianteCodigoRudeDto countEstudianteEstadoAndCodigoRueAndBusqueda(
            @Param("estados") String[] estados,
            @Param("codigoRue") int codigoRue,
            @Param("busqueda") String busqueda,
            @Param("estadoMatricula") String[] estadoMatricula);

    @Query(value = """
            SELECT COUNT(*) as total
            FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.nombre ilike concat('%', :busqueda, '%')
            AND e.estado_matricula ILIKE ANY (ARRAY[:estadoMatricula]::text[])
            AND e.estado_tramite IN (:estados)
            """, nativeQuery = true)
    CountEstudianteCodigoRudeDto countEstudianteEstadoAndBusqueda(
            @Param("estados") String[] estados,
            @Param("busqueda") String busqueda,
            @Param("estadoMatricula") String[] estadoMatricula);

    @Query(value = """
            SELECT
            e.cod_ue_id,
            e.codigo_rude,
            e.estado_tramite AS estado,
            e.archivo_foto_digital,
            e.archivo_foto_digital_estado,
            e.archivo_declaracion_jurada,
            e.archivo_declaracion_jurada_estado,
            e.archivo_declaracion_jurada_firmada,
            e.archivo_declaracion_jurada_firmada_estado
            FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.cod_ue_id = :codigoRue
            AND e.paralelo = :paralelo
            ORDER BY e.paralelo ASC, e.ap_paterno ASC, e.ap_materno ASC, e.nombre ASC
            """, nativeQuery = true)
    List<ListRudeEstudianteCodigoRueAndParaleloDto> listRudeEstudianteCodigoRueAndParalelo(
            @Param("codigoRue") int codigoRue,
            @Param("paralelo") String paralelo);

    @Query(value = """
            SELECT
            e.cod_ue_id,
            e.codigo_rude,
            e.estado_tramite AS estado,
            e.archivo_foto_digital,
            e.archivo_foto_digital_estado,
            e.archivo_declaracion_jurada,
            e.archivo_declaracion_jurada_estado,
            e.archivo_declaracion_jurada_firmada,
            e.archivo_declaracion_jurada_firmada_estado
            FROM operativo.vw_estudiantes_diploma_documento_6to e
            WHERE e.cod_ue_id = :codigoRue
            ORDER BY e.paralelo ASC, e.ap_paterno ASC, e.ap_materno ASC, e.nombre ASC
            """, nativeQuery = true)
    List<ListRudeEstudianteCodigoRueAndParaleloDto> listRudeEstudianteCodigoRue(
            @Param("codigoRue") int codigoRue);
}
