package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.ParametroEntity;

@Repository
public interface ParametroRepository extends JpaRepository<ParametroEntity, Long> {

    @Query("SELECT p.grupo FROM ParametroEntity p WHERE p.grupo = :grupo")
    List<String> findGrupo(String grupo);

}
