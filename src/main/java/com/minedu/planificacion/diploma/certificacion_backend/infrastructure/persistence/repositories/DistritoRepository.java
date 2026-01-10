package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.ViewDistritos;

@Repository
public interface DistritoRepository extends CrudRepository<ViewDistritos, Integer> {

}
