package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.TramiteEntity;

@Repository
public interface TramiteRepository extends JpaRepository<TramiteEntity, Integer> {

    /**
     * Busca un trámite por código RUDE
     */
    Optional<TramiteEntity> findByCodigoRude(String codigoRude);

    /**
     * Busca trámites por estado
     */
    List<TramiteEntity> findByEstado(String estado);

    /**
     * Busca trámites por tipo
     */
    List<TramiteEntity> findByTipoTramite(String tipoTramite);

    /**
     * Busca trámites por revisor
     */
    List<TramiteEntity> findByIdRevisor(Integer idRevisor);

    /**
     * Actualiza el estado de un trámite
     */
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE operativo.tramites
            SET estado = :estado,
                fecha_modificacion = :fechaModificacion,
                usuario_modificacion = :usuarioModificacion
            WHERE codigo_rude = :codigoRude
            """, nativeQuery = true)
    int updateEstado(
            @Param("codigoRude") String codigoRude,
            @Param("estado") String estado,
            @Param("fechaModificacion") LocalDate fechaModificacion,
            @Param("usuarioModificacion") String usuarioModificacion);

    /**
     * Actualiza el revisor de un trámite
     */
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE operativo.tramites
            SET id_revisor = :idRevisor,
                fecha_modificacion = :fechaModificacion,
                usuario_modificacion = :usuarioModificacion
            WHERE codigo_rude = :codigoRude
            """, nativeQuery = true)
    int updateRevisor(@Param("codigoRude") String codigoRude,
            @Param("idRevisor") Integer idRevisor,
            @Param("fechaModificacion") LocalDate fechaModificacion,
            @Param("usuarioModificacion") String usuarioModificacion);

    /**
     * Busca trámites que pueden derivarse (estado = 'C')
     */
    @Query(value = "SELECT * FROM operativo.tramites WHERE estado = 'C'", nativeQuery = true)
    List<TramiteEntity> findTramitesDerivables();

    /**
     * Verifica si un trámite existe por código RUDE
     */
    boolean existsByCodigoRude(String codigoRude);

    /**
     * Cuenta trámites por estado
     */
    @Query(value = "SELECT COUNT(*) FROM operativo.tramites WHERE estado = :estado", nativeQuery = true)
    Long countByEstado(@Param("estado") String estado);

    /*
     * Actualiza el estado de trámites por una lista de códigos RUDE
     */
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE operativo.tramites
            SET estado = :derivarNombre, es_rezagado = :esRezagado
            WHERE codigo_rude IN (:codigoRude)
            """, nativeQuery = true)
    Integer updateRudeEstudianteCodigoRude(
            @Param("codigoRude") List<String> codigoRude,
            @Param("derivarNombre") String derivarNombre,
            @Param("esRezagado") Boolean esRezagado);

    /*
     * Actualiza el estado de trámites por una lista de códigos RUDE
     */
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE operativo.tramites
            SET estado = :estado,
            estado_anterior = :estadoAnterior
            WHERE codigo_rude IN (:codigoRude)
            """, nativeQuery = true)
    Integer updateBandejaEstado(
            @Param("codigoRude") List<String> codigoRude,
            @Param("estado") String estado,
            @Param("estadoAnterior") String estadoAnterior);
}
