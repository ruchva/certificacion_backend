package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.ModuloEntity;

public interface ModuloRepository extends JpaRepository<ModuloEntity, Long> {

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
