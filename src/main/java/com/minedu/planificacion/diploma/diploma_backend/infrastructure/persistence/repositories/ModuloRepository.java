package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.ParaleloTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.ModuloEntity;

public interface ModuloRepository extends JpaRepository<ModuloEntity, Long> {

    /**
     * Retorna la lista de paralelos (A, B, C, ...) que tiene una unidad educativa
     * asignada a un usuario, desde la vista remota
     *
     * @param idUsuario ID del usuario (director o técnico asignado)
     * @param codSieUe  Código SIE de la unidad educativa
     * @return Lista de paralelos disponibles (A, B, C, ...) asociados a esa UE
     */
    @Query(value = """
            WITH datos AS (
                SELECT ue.cod_ue_id , ue.cantidad_paralelos
                FROM sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ue
                WHERE ue.usuario_id = :idUsuario and ue.cod_ue_id = :codSieUe
            )
            SELECT
                gs AS id,
                CHR(64 + gs) AS paralelo,
                '' AS observacion
            FROM datos d
            CROSS JOIN generate_series(1, d.cantidad_paralelos) AS gs
            ORDER BY gs
            """, nativeQuery = true)
    List<ParaleloTypeDto> findParalelosDirectorPorUE(@Param("idUsuario") int idUsuario,
            @Param("codSieUe") int codSieUe);

    /*
     * Retorna todas las Unidades Educativas (UE) asociadas a un usuario
     * específico desde la vista remota.
     *
     * @param idUsuario ID del usuario (director o técnico asignado)
     *
     * @return Lista de códigos SIE de las unidades educativas asociadas al usuario
     */
    @Query(value = """
                SELECT ue.cod_ue_id AS id_unidad_educativa
                FROM sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ue
                WHERE ue.usuario_id =:idUsuario
            """, nativeQuery = true)
    ArrayList<String> findUEPorDirector(@Param("idUsuario") int idUsuario);

    @Query("SELECT DISTINCT m FROM ModuloEntity m LEFT JOIN FETCH m.hijos")
    List<ModuloEntity> findAllWithHijos();
}
