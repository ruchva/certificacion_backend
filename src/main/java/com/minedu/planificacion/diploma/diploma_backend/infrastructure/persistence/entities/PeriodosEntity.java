package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "periodos", schema = "operativo")
@Data
public class PeriodosEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Integer id;

  @Column(name = "nombre", nullable = false, length = 255)
  private String nombre;

  @Column(name = "label", nullable = false, length = 255)
  private String label;

  @Column(name = "inicio", nullable = false, length = 255)
  private String inicio;

  @Column(name = "fin", nullable = false, length = 255)
  private String fin;

  @Column(name = "estado", nullable = false, length = 255)
  private String estado;
}
