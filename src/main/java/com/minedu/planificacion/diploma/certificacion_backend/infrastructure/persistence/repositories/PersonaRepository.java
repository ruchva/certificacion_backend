package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.PersonaEntity;

public interface PersonaRepository extends JpaRepository<PersonaEntity, Long> {
}
