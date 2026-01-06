package com.minedu.planificacion.diploma.diploma_backend.application.listeners;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.ActaAutorizacionDistritoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ActaAutorizacionEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ActaAutorizacionUnidadEducativaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.DocumentosService;
import com.minedu.planificacion.diploma.diploma_backend.domain.events.ActaFirmadaCargadaEvent;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.TramiteRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ActaFirmadaCargadaListener {

    private final DocumentosService documentosService;
    private final TramiteRepository tramiteRepository;

    @EventListener
    @Transactional
    public void onActaFirmadaCargada(ActaFirmadaCargadaEvent event) {
        log.info("Evento recibido: Acta firmada cargada para gestión {}", event.getGestion());

        if (event.getCodigoDistrito() != 0) {
            log.info("Código de distrito : {}", event.getCodigoDistrito());

            try {
                ActaAutorizacionDistritoDto datosActa = documentosService.obtenerDatosActaAutorizacion(event.getCodigoDistrito(), "PROMIVIDO");

                List<String> codigosRude = new ArrayList<>();
                for (ActaAutorizacionUnidadEducativaDto acta : datosActa.getUnidadesEducativas()) {
                    for (ActaAutorizacionEstudianteDto estudiante : acta.getEstudiantes()) {
                        codigosRude.add(estudiante.getCodigoRude());
                    }
                }

                if (!codigosRude.isEmpty()) {
                    int batchSize = 500;
                    int totalActualizados = 0;

                    for (int i = 0; i < codigosRude.size(); i += batchSize) {
                        int end = Math.min(i + batchSize, codigosRude.size());
                        List<String> batch = codigosRude.subList(i, end);

                        //Cambia estado a Diploma Pendiente y guarda el estado anterior
                        tramiteRepository.updateBandejaEstado(batch, "DP", "JL");
                        totalActualizados += batch.size();
                        log.debug("Procesado lote {}/{} - {} registros", (i / batchSize) + 1,
                                 (codigosRude.size() + batchSize - 1) / batchSize, batch.size());
                    }

                    log.info("Estado de {} trámites actualizado a DG para distrito {}", totalActualizados, event.getCodigoDistrito());
                }

                log.info("Actualización de datos completada exitosamente para gestión {}", event.getGestion());
            } catch (Exception e) {
                log.error("Error al procesar el evento de acta firmada cargada para gestión {}",
                         event.getGestion(), e);
                throw e;
            }
        } else {
            log.warn("Evento recibido sin datos de acta para gestión {}", event.getGestion());
        }
    }
}
