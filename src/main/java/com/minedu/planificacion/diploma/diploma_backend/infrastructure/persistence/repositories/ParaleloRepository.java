package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.ParalelosEntity;

@Repository
public interface ParaleloRepository extends JpaRepository<ParalelosEntity, UUID> {

    /**
     * Obtiene todos los paralelos de una unidad educativa específica
     * @param idUnidadEducativa ID de la unidad educativa
     * @return Lista de paralelos
     */
    @Query(value = """
            SELECT cantidad_paralelos
            FROM sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to
            WHERE cod_ue_id = :idUnidadEducativa
            """, nativeQuery = true)
    Integer findParalelosByUnidadEducativaId(@Param("idUnidadEducativa") int idUnidadEducativa);

    /**
     * Obtiene todos los paralelos activos
     * @return Lista de paralelos activos
     */
    @Query(value = """
            SELECT p.* FROM core.paralelos p
            WHERE p.estado_paralelo = 'ACTIVO'
            ORDER BY p.nombre_paralelo
            """, nativeQuery = true)
    List<ParalelosEntity> findAllActivos();
}
