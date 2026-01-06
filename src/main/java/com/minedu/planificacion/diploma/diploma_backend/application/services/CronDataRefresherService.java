package com.minedu.planificacion.diploma.diploma_backend.application.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class CronDataRefresherService {

    private static final Logger logger = LoggerFactory.getLogger(CronDataRefresherService.class);
    private final JdbcTemplate jdbcTemplate;

    public CronDataRefresherService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Ejecutar todos los días a las 04:00 AM
    // Formato CRON: segundo, minuto, hora, día, mes, día-semana
    @Scheduled(cron = "0 0 4 * * ?")
    public void sincronizarVistasMaterializadas() {
        logger.info("Iniciando sincronización de vistas materializadas remotas...");
        try {
            // función local que usa dblink
            jdbcTemplate.execute("select operativo.refrescante_remoto()");
            logger.info("Sincronización finalizada con éxito.");
        } catch (Exception e) {
            logger.error("Error crítico al sincronizar datos: ", e);
        }
    }
}
