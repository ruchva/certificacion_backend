package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PeriodosModel {
  private Integer id;
  private String nombre;
  private String label;
  private String inicio;
  private String fin;
  private Boolean estado;
}
