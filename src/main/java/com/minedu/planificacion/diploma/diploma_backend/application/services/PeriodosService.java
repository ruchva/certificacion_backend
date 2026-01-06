package com.minedu.planificacion.diploma.diploma_backend.application.services;

import java.util.List;

import com.minedu.planificacion.diploma.diploma_backend.domain.models.PeriodoUpdateModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.PeriodosModel;

public interface PeriodosService {
  List<PeriodosModel> lista();

  PeriodosModel periodoId(Integer id);

  Integer periodoUpdateId(Integer id, PeriodoUpdateModel fechas);

  Integer activar(String fecha);

  Integer desactivar();

  void cerrarRevisionTecnicaSiCorresponde();

}
