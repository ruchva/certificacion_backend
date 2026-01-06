package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.ObservacionesCustomEntity;

@Repository
public interface ObservacionesCustomRepository extends JpaRepository<ObservacionesCustomEntity, Long> {
    @Transactional
    @Query(value = "insert into operativo.observaciones_custom(glosa, tipo) values (:mensaje, :tipo) returning id", nativeQuery = true)
    Long insertObservacionesCustom(@Param("mensaje") String mensaje, @Param("tipo") String tipo);

    @Modifying
    @Query(value = """
        insert into operativo.tramite_observaciones (id_tramite, id_observacion, descripcion_adicional, fecha_registro, usuario_registro, estado, id_observacion_custom)
        values (:idTramite, :idObservacion, :descripcionAdicional, :fechaRegistro, :usuarioRegistro, :estado, :idObservacionCustom)
    """, nativeQuery = true)
    int insertTramiteObservaciones(
        @Param("idTramite") Integer idTramite,
        @Param("idObservacion") Long idObservacion,
        @Param("descripcionAdicional") String descripcionAdicional,
        @Param("fechaRegistro") LocalDateTime fechaRegistro,
        @Param("usuarioRegistro") String usuarioRegistro,
        @Param("estado") Boolean estado,
        @Param("idObservacionCustom") Long idObservacionCustom
    );
}
