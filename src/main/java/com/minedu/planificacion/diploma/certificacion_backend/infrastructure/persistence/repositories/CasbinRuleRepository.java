package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.CasbinRuleEntity;

public interface CasbinRuleRepository extends JpaRepository<CasbinRuleEntity, Long> {
    List<CasbinRuleEntity> findByV3(String v3);
}
