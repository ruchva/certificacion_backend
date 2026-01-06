package com.minedu.planificacion.diploma.diploma_backend.domain.events;

import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.minedu.planificacion.diploma.diploma_backend.application.services.TramiteEstadoService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.impl.RedisJobQueueImpl;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.TipoImagenEnum;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
/**
 * Evento para procesar cuando una FOTOGRAFIA se cargar
 * Solo si el tipo de imagen es FOTOGRAFIA
 */
public class FotografiaCargadaEventListener {

    private final RedisJobQueueImpl redisJobQueue;
    private final TramiteEstadoService tramiteEstadoService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleImagenCargada(FotografiaCargadaEvent event) {
        try {
            String codigoRude = event.getCodigoRude();
            String tipoImagen = event.getTipoImagen();

            TipoImagenEnum tipo = TipoImagenEnum.fromString(tipoImagen);

            if (tipo != null) {
                tramiteEstadoService.actualizarEstadoPorDocumento(codigoRude, tipo);
            } else {
                log.warn("Tipo de imagen no soportado: {}", tipoImagen);
            }

            if ("FOTOGRAFIA".equals(tipoImagen)) {
                Map<String, Object> payload = Map.of("idEstudiante", codigoRude);
                redisJobQueue.enqueueJob("declaracionJurada", payload);
                log.info("Declaración jurada enviada a Redis estudiante: {}", codigoRude);
            }

        } catch (Exception e) {
            log.error("ERROR al procesar evento de fotografia cargada estudiante: {}", event.getCodigoRude(), e);
        }
    }
}
