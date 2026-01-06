package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.DeclaracionJuradaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.DeclaracionJuradaService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.StorageService;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.InformacionEstudianteProjection;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.EstudiantesRepository;
import com.minedu.planificacion.diploma.diploma_backend.shared.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeclaracionJuradaServiceImpl implements DeclaracionJuradaService {
     @Value("${app.s3.bucket-name}")
    private String BUCKET_NAME;
    private static final int EXPIRATION_HOURS = 1;

    private final EstudiantesRepository estudiantesRepository;
    private final RedisJobQueueImpl redisJobQueue;
    private final StorageService storageService;

    @Override
    public DeclaracionJuradaDto declaracionJurada(String codigoRude) {
        InformacionEstudianteProjection informacionEstudiante = estudiantesRepository
                .findEstudiantePorCodigoRude(codigoRude);

        String anio = Utils.fecha().split("-")[0];
        String nombreDepartamento = informacionEstudiante.getNombreDepartamento();
        int codigoDistrito = informacionEstudiante.getCodigoDistrito();
        int codigoRue = informacionEstudiante.getCodigoRue();
        String paralelo = informacionEstudiante.getParalelo();

        String[] extensiones = { ".pdf", ".jpg", ".png" };
        String archivoDeclaracionJurada = null;

        for (String ext : extensiones) {
            String path = Utils.buildArchivoPath(
                    anio, nombreDepartamento, codigoDistrito, codigoRue,
                    paralelo, codigoRude, "declaracion_jurada", ext);
            if (storageService.checkFileExist(path)) {
                archivoDeclaracionJurada = path;
                break;
            }
        }

        if (archivoDeclaracionJurada == null) {
            redisJobQueue.enqueueJob("declaracionJurada", Map.of("idEstudiante", codigoRude));

            int reintentos = 3;
            int delayMs = 1000;
            boolean shouldStop = false;
            for (int i = 0; i < reintentos && !shouldStop; i++) {
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    shouldStop = true;
                }
                if (!shouldStop) {
                    for (String ext : extensiones) {
                        String path = Utils.buildArchivoPath(
                                anio, nombreDepartamento, codigoDistrito, codigoRue,
                                paralelo, codigoRude, "declaracion_jurada_firmada", ext);
                        if (storageService.checkFileExist(path)) {
                            archivoDeclaracionJurada = path;
                            shouldStop = true;
                            break;
                        }
                    }
                }
            }

            if (archivoDeclaracionJurada == null) {
                archivoDeclaracionJurada = Utils.buildArchivoPath(
                        anio, nombreDepartamento, codigoDistrito, codigoRue,
                        paralelo, codigoRude, "declaracion_jurada_firmada", ".pdf");
            }
        }

        String urlFile = storageService.generateSignedUrl(BUCKET_NAME, archivoDeclaracionJurada, EXPIRATION_HOURS);

        DeclaracionJuradaDto declaracionJuradaModel = new DeclaracionJuradaDto();
        declaracionJuradaModel.setUrl(urlFile);
        return declaracionJuradaModel;
    }
}
