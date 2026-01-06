package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.PeriodosDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.PeriodosEntity;

import jakarta.transaction.Transactional;

@Repository
public interface PeriodosRepository extends JpaRepository<PeriodosEntity, Integer> {
  @Query(value = """
          SELECT
          id AS id,
          nombre AS nombre,
          label AS label,
          inicio AS inicio,
          fin AS fin,
          estado AS estado
          FROM operativo.periodos
          ORDER BY id ASC
      """, nativeQuery = true)
  List<PeriodosDto> listar();

  @Query(value = """
          SELECT
          id AS id,
          nombre AS nombre,
          label AS label,
          inicio AS inicio,
          fin AS fin,
          estado AS estado
          FROM operativo.periodos
          WHERE id = :id
          ORDER BY id ASC
      """, nativeQuery = true)
  PeriodosDto periodoId(@Param("id") Integer id);

  @Modifying
  @Transactional
  @Query(value = """
          UPDATE operativo.periodos
          SET inicio = :inicio, fin = :fin
          WHERE id = :id
      """, nativeQuery = true)
  Integer update(
      @Param("id") Integer id, @Param("inicio") String inicio, @Param("fin") String fin);

  @Modifying
  @Transactional
  @Query(value = """
          UPDATE operativo.periodos
          set estado = TRUE
          WHERE :fecha BETWEEN inicio AND fin
      """, nativeQuery = true)
  Integer activar(
      @Param("fecha") String fecha);

  @Modifying
  @Transactional
  @Query(value = """
          UPDATE operativo.periodos
          set estado = FALSE
      """, nativeQuery = true)
  Integer desactivar();

  @Query(value = """
          SELECT
              id AS id,
              nombre AS nombre,
              label AS label,
              inicio AS inicio,
              fin AS fin,
              estado AS estado
          FROM operativo.periodos
          WHERE estado = TRUE
          LIMIT 1
      """, nativeQuery = true)
  PeriodosDto obtenerPeriodoActivo();

}
