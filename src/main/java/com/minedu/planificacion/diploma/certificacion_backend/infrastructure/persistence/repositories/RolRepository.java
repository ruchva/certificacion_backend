package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.RolEntity;

@Repository
public interface RolRepository extends JpaRepository<RolEntity, Long> {

    @Query("SELECT r FROM RolEntity r WHERE r.estado = 'ACTIVO'")
    List<RolEntity> findAllRolesActivos();

}
