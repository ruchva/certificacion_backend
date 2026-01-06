package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.LoteImpresionEntity;

public interface LoteImpresionRepository extends JpaRepository<LoteImpresionEntity, Long> {

    @Modifying
    @Query("UPDATE LoteImpresionEntity l SET l.estado = :estado WHERE l.idLote IN :ids")
    void updateEstadoByIds(@Param("ids") List<Long> ids, @Param("estado") Integer estado);

    @Modifying
    @Query("""
                UPDATE LoteImpresionEntity l
                SET l.generado = l.generado + :incremento,
                    l.estado = CASE WHEN (l.generado + :incremento) >= l.cantidad THEN 1 ELSE l.estado END
                WHERE l.idLote = :idLote
            """)
    void incrementGenerado(@Param("idLote") Long idLote, @Param("incremento") int incremento);

    @Query("""
                SELECT l
                FROM LoteImpresionEntity l
                WHERE l.codSieUe = :codSieUe
                  AND l.idDistrito = :idDistrito
                  AND l.idDepartamento = :idDepartamento
                  AND l.estado = :estado
            """)
    Optional<LoteImpresionEntity> findExisting(
            @Param("codSieUe") Long codSieUe,
            @Param("idDistrito") Long idDistrito,
            @Param("idDepartamento") Long idDepartamento,
            @Param("estado") Integer estado);
}
