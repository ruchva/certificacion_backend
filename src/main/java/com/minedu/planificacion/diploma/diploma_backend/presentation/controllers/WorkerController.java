package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.AuthResponseDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.FirmaResultDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.WorkerResultDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.DiplomaService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/worker")
@RequiredArgsConstructor
public class WorkerController {

    private final DiplomaService diplomaService;
    private final SimpMessagingTemplate messagingTemplate;

    @PostMapping("/save-worker-result")
    public ResponseEntity<AuthResponseDto> saveWorkerResult(@RequestBody String rawJson) throws JsonMappingException, JsonProcessingException {

        ObjectMapper mapper = new ObjectMapper();
        log.info("JSON crudo recibido: {}", rawJson); // Ver exactamente qué envía el worker
        WorkerResultDto workerResult = mapper.readValue(rawJson, WorkerResultDto.class);

        log.info("cantidad: {} (tipo: {})", workerResult.getLoteInfo().getCantidad(),
        workerResult.getLoteInfo().getCantidad().getClass());

        diplomaService.saveWorkerResult(workerResult);
        return ResponseEntity.ok(AuthResponseDto.builder()
                .finalizado(true)
                .status(workerResult.getStatus())
                .mensaje("Resultados del worker guardados exitosamente.").build());

    }

    @PostMapping("/save-signature-result")
    public ResponseEntity<AuthResponseDto> saveSignatureResult(@RequestBody FirmaResultDto signatureResult) {
        diplomaService.saveSignatureResult(signatureResult);

        String status = signatureResult.getStatus();
        String message;

        if ("FAILED".equalsIgnoreCase(status)) {
            message = "No se firmó ningún diploma, verifique que su PIN no esté caducado o incorrecto.";
        } else if ("COMPLETED".equalsIgnoreCase(status)) {
            message = "Diplomas firmados y guardados en el storage.";
        } else {
            message = "Resultados de la firma procesados.";
        }

        return ResponseEntity.ok(AuthResponseDto.builder()
                .finalizado(true)
                .status(status)
                .mensaje(message)
                .build());
    }

    // ! completar
    @GetMapping("/job/{estado}")
    public String estadoJob(@PathVariable String estado) {
        // Lógica para obtener el estado del trabajo
        return "Estado del trabajo: " + estado;
    }

    @PostMapping("/generacion-progress")
    public ResponseEntity<AuthResponseDto> generacionProgress(@RequestBody Map<String, Object> progress) {

        log.info("Notificación de progreso recibida del worker: {}", progress);
        String username = (String) progress.get("username");
        // JobProgressDto.fromMap(...) is not available; use the raw progress map as the payload
        Map<String, Object> progressDto = progress;

        if (username != null && !username.isBlank()) {
            String destination = "/topic/generacion-progress/" + username;
            log.info("Enviando WebSocket a {}: {}", destination, progressDto);
            messagingTemplate.convertAndSend(destination, progressDto);
            log.info("Progreso del job {} enviado al topic {}", progress.get("jobId"), destination);
        }

        return ResponseEntity.ok(AuthResponseDto.builder().finalizado(true).mensaje("Progreso recibido.").build());

    }

    @PostMapping("/firma-progress")
    public ResponseEntity<AuthResponseDto> firmaProgress(@RequestBody Map<String, Object> progress) {

        log.info("Notificación de progreso recibida del worker: {}", progress);
        String username = (String) progress.get("username");
        // JobProgressDto.fromMap(...) is not available; use the raw progress map as the payload
        Map<String, Object> progressDto = progress;

        if (username != null && !username.isBlank()) {
            String destination = "/topic/firma-progress/" + username;
            log.info("Enviando WebSocket a {}: {}", destination, progressDto);
            messagingTemplate.convertAndSend(destination, progressDto);
            log.info("Progreso del job {} enviado al topic {}", progress.get("jobId"), destination);
        }

        return ResponseEntity.ok(AuthResponseDto.builder().finalizado(true).mensaje("Progreso recibido.").build());

    }

}
