package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.PeriodosDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.PeriodosService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.PeriodoUpdateModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.PeriodosModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.PeriodosRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.TramitesRepository;
import com.minedu.planificacion.diploma.diploma_backend.shared.Utils;

@Service
public class PeriodosServiceImpl implements PeriodosService {

  private final TramitesRepository tramitesRepository;
  @Autowired
  private PeriodosRepository periodosRepository;

  PeriodosServiceImpl(TramitesRepository tramitesRepository) {
    this.tramitesRepository = tramitesRepository;
  }

  @Override
  public List<PeriodosModel> lista() {
    List<PeriodosDto> periodos = periodosRepository.listar();
    List<PeriodosModel> listaPeriodos = periodos.stream().map(obs -> {
      PeriodosModel periodosModel = new PeriodosModel();
      periodosModel.setId(obs.getId());
      periodosModel.setNombre(obs.getNombre());
      periodosModel.setLabel(obs.getLabel());
      periodosModel.setInicio(Utils.formatoFecha(obs.getInicio()));
      periodosModel.setFin(Utils.formatoFecha(obs.getFin()));
      periodosModel.setEstado(obs.getEstado());
      return periodosModel;
    }).collect(Collectors.toList());

    return listaPeriodos;
  }

  @Override
  public PeriodosModel periodoId(Integer id) {
    PeriodosModel periodo = new PeriodosModel();

    try {
      PeriodosDto periodoDto = periodosRepository.periodoId(id);

      periodo.setId(periodoDto.getId());
      periodo.setNombre(periodoDto.getNombre());
      periodo.setLabel(periodoDto.getLabel());
      periodo.setInicio(periodoDto.getInicio());
      periodo.setFin(periodoDto.getFin());
      periodo.setEstado(periodoDto.getEstado());
    } catch (Exception e) {
      System.out.println("Error: " + e);
    }

    return periodo;
  }

  @Override
  public Integer periodoUpdateId(Integer id, PeriodoUpdateModel fechas) {
    Integer resultado = 0;
    try {
      resultado = periodosRepository.update(
          id,
          Utils.formatoFechaEstandar(fechas.getInicio()),
          Utils.formatoFechaEstandar(fechas.getFin()));
    } catch (Exception e) {
      System.out.println("Error; " + e);
      resultado = 0;
    }
    return resultado;
  }

  @Override
  public Integer activar(String fecha) {
    Integer resultado = 0;
    try {
      resultado = periodosRepository.activar(fecha);
    } catch (Exception e) {
      System.out.println("Error; " + e);
      resultado = 0;
    }
    return resultado;
  }

  @Override
  public Integer desactivar() {
    Integer resultado = 0;
    try {
      resultado = periodosRepository.desactivar();
    } catch (Exception e) {
      System.out.println("Error; " + e);
      resultado = 0;
    }
    return resultado;
  }

  @Override
  public void cerrarRevisionTecnicaSiCorresponde() {
    PeriodosDto periodoActivo = periodosRepository.obtenerPeriodoActivo();

    if (periodoActivo == null)
      return;

    if ("BotonRevisionTecnico".equals(periodoActivo.getNombre())) {
      tramitesRepository.actualizarEstadosODyTL_a_RZ();
    }
  }

}
