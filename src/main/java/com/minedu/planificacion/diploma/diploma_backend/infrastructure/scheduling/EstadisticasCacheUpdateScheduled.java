package com.minedu.planificacion.diploma.diploma_backend.infrastructure.scheduling;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.minedu.planificacion.diploma.diploma_backend.application.services.EstadisticasService;

@Component
public class EstadisticasCacheUpdateScheduled {
    @Autowired
    private EstadisticasService estadisticasService;

    @Scheduled(fixedRate = 60 * 60 * 1000)
    public void periodo() {
        estadisticasService.estadisticasUpdate();
    }
}
