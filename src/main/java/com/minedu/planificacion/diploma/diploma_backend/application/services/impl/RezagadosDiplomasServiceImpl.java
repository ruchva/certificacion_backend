package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.DiplomaForSignatureDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.RezagadosDiplomasService;
import com.minedu.planificacion.diploma.diploma_backend.domain.interfaces.HttpService;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.config.AppConfig;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.RezagadosRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RezagadosDiplomasServiceImpl implements RezagadosDiplomasService {
	private final SimpMessagingTemplate messagingTemplate;
	private final Executor taskExecutor;
	private final AppConfig appConfig;
	private final HttpService httpService;
	private final RezagadosRepository rezagadosRepository;

	@Override
	@Transactional
	public String enviarDiplomasFirmaPorCodigoDistritoAsync(int codigoDistrito, String codigoRude, String username, String pin) {
		String jobId = "firma-distrito-" + codigoDistrito + "-" + UUID.randomUUID().toString().substring(0, 8);
		String destination = "/topic/firma-progress/" + username;

		CompletableFuture.runAsync(() -> {
			log.info("Job [{}]: Iniciando proceso de firma para distrito {}.", jobId, codigoDistrito);
			
			try {
				// Etapa 1: Buscando diplomas (Progreso 10%)
				log.info("Enviando WebSocket a {}: {}", destination, "Buscando diplomas para firmar...");

				messagingTemplate.convertAndSend(
					destination,
					Map.<String, Object>of(
						"jobId", jobId,
						"status", "IN_PROGRESS",
						"progress", 10,
						"message", "Buscando diplomas para firmar..."
					)
				);

				List<Map<String, Object>> diplomas = rezagadosRepository.datosEstudianteDiplomaFirmaDepartamental(codigoDistrito, codigoRude);

				if (diplomas.isEmpty()) {
					log.warn("Job [{}]: No se encontraron diplomas pendientes de firma para el distrito {}.", jobId, codigoDistrito);
					messagingTemplate.convertAndSend(
						destination,
						Map.<String, Object>of(
							"jobId", jobId,
							"status", "FAILED",
							"progress", 100,
							"message", "No se encontraron diplomas pendientes de firma."
						)
					);
					return;
				}

				log.info("Job [{}]: Se encontraron {} diplomas para firmar en el distrito {}.", jobId, diplomas.size(), codigoDistrito);

				// Etapa 2: Enviando a firmar (Progreso 30%)
				log.info("Enviando WebSocket a {}: {}", destination, "Enviando lote al servicio de firma. Esperando respuesta...");

				messagingTemplate.convertAndSend(
					destination,
					Map.<String, Object>of(
						"jobId", jobId,
						"status", "IN_PROGRESS",
						"progress", 30,
						"message", "Enviando lote al servicio de firma. Esperando respuesta..."
					)
				);

				log.info("Job [{}]: Enviando {} diplomas al servicio de firma.", jobId, diplomas.size());
				enviarLoteFirmaDigital(castDiplomaForSignatureDto(diplomas), jobId, username, pin);
			} catch (Exception e) {
				log.error("Error en el proceso asíncrono de firma para job {}: {}", jobId, e.getMessage(), e);
				messagingTemplate.convertAndSend(
					destination,
					Map.<String, Object>of(
						"jobId", jobId,
						"status", "FAILED",
						"progress", 100,
						"message", "Error al iniciar el proceso de firma: " + e.getMessage()
					)
				);
			}
		}, taskExecutor);

		return jobId;
	}

	private void enviarLoteFirmaDigital(List<DiplomaForSignatureDto> diplomas, String jobId, String username, String pin) {
		String urlApi = appConfig.getJacobitus().getApi();
		// Añadimos jobId y username al payload que se envía al servicio externo
		Map<String, Object> payload = Map.of(
			"jobId", jobId,
			"username", username,
			"diplomas", diplomas,
			"pin", pin
		);
		httpService.executePostRequest(urlApi, "/firmar-lote", payload, new TypeReference<Map<String, Object>>() {});
	}

	public List<DiplomaForSignatureDto> castDiplomaForSignatureDto(List<Map<String, Object>> diplomas) {
		Map<String, Object> firstDiplomaMap = diplomas.get(0);

		DiplomaForSignatureDto diploma = new DiplomaForSignatureDto();
		diploma.setDiplomaGenerado((String) firstDiplomaMap.get("diploma_generado"));
		diploma.setIdLote((Long) firstDiplomaMap.get("id_lote"));
		diploma.setCodigoRude((String) firstDiplomaMap.get("codigo_rude"));
		return List.of(diploma);
	}
}
