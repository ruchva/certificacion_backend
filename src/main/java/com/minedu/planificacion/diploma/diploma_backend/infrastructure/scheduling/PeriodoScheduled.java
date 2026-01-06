package com.minedu.planificacion.diploma.diploma_backend.infrastructure.scheduling;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.minedu.planificacion.diploma.diploma_backend.application.services.PeriodosService;
import com.minedu.planificacion.diploma.diploma_backend.shared.Utils;

@Component
public class PeriodoScheduled {
  @Autowired
  private PeriodosService periodosService;

  @Scheduled(cron = "1 59 23 * * ?")
  public void periodo() {
    String fecha = Utils.fechaCompleta();

    try {
      periodosService.desactivar();
      periodosService.activar(fecha);

      // cerrar revisión técnica solo si corresponde
      periodosService.cerrarRevisionTecnicaSiCorresponde();
    } catch (Exception e) {
      System.out.println("Error: " + e);
    }
  }
}
