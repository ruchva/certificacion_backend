package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.certificacion_backend.application.dto.DiplomaCertificacionDto;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.DiplomaEntity;

import io.lettuce.core.dynamic.annotation.Param;

@Repository
public interface DiplomaRepository extends CrudRepository<DiplomaEntity, Long> {

    Page<DiplomaEntity> findAll(Pageable pageable);

    @Query(value = "SELECT serie, secuencia FROM operativo.next_serie_secuencias(:sigla, CAST(:gestion AS smallint))", nativeQuery = true)
    Object getNextSerieSecuencia(@Param("sigla") String sigla, @Param("gestion") Integer gestion);

    @Query(value = "select * from operativo.diplomas where url_diploma_generado = :diplomaPath and lote_impresion = :idLote", nativeQuery = true)
    Optional<DiplomaEntity> findByDiplomaPath(@Param("diplomaPath") String diplomaPath, @Param("idLote") Long idLote);

    @Query(value = "select * from operativo.diplomas where codigo_verificacion = :codigoVerificacion", nativeQuery = true)
    Optional<DiplomaEntity> findByCodigoVerificacion(String codigoVerificacion);

    @Query(value = """
                select url_diploma_firmado
                from operativo.diplomas d
                 join operativo.lotes_impresion li on d.lote_impresion = li.id_lote
                where li.cod_sie_ue = :unidadEducativaId
            """, nativeQuery = true)
    List<String> findUrlDiplomasFirmadosByUnidadEducativa(@Param("unidadEducativaId") Long unidadEducativaId);

    @Query(value = """
                select url_diploma_firmado
                from operativo.diplomas d
                 join operativo.lotes_impresion li on d.lote_impresion = li.id_lote
                where li.id_distrito = :distritoId
            """, nativeQuery = true)
    List<String> findUrlDiplomasFirmadosByDistrito(@Param("distritoId") Long distritoId);

    @Query(value = """
            select ve.gestion
            	,ve.codigo_rude as rude
            	,ve.cedula as cedulaIdentidad
            	,ve.ap_paterno as apellidoPaterno
            	,ve.ap_materno as apellidoMaterno
            	,ve.nombre as nombres
            	,ve.fecha_nacimiento as fechaNacimiento
            	,ve.nombre_departamento as departamento
            	,ve.provincia
            	,ve.localidad
            	,ve.empareja_sereci as contrastado
            	,d.cod_verificacion_amigable as codigoCertificacion
            from operativo.diplomas d
            	join operativo.tramites t on d.id_tramite = t.id_tramite
            	join operativo.vw_estudiantes_diploma_documento_6to ve on t.codigo_rude = ve.codigo_rude
            where ve.codigo_distrito = :distritoId
            """, nativeQuery = true)
    List<DiplomaCertificacionDto> findDiplomaCertificacionByDistrito(@Param("distritoId") Long distritoId);

}
