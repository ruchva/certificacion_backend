package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.TramiteObservacionEntity;

@Repository
public interface TramiteObservacionRepository extends JpaRepository<TramiteObservacionEntity, Integer> {
}
