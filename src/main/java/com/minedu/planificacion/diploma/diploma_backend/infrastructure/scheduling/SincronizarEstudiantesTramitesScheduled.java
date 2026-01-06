package com.minedu.planificacion.diploma.diploma_backend.infrastructure.scheduling;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.minedu.planificacion.diploma.diploma_backend.application.services.SincronizarEstudiantesTramitesService;

@Component
public class SincronizarEstudiantesTramitesScheduled {
    @Autowired
    private SincronizarEstudiantesTramitesService sincronizarEstudiantesTramitesService;

    @Scheduled(cron = "0 0 0 * * *")
    public void periodo() {
        sincronizarEstudiantesTramitesService.sincronizarEstudiantesTramites();
    }
}
