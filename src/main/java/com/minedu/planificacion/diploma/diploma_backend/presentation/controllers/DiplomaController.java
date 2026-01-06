package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.DiplomaGenerateDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.DistritoDiplomasResumenDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.VerifySoftkeyPinRequest;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.WorkerRequestDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.WorkerResultDto.LoteInfo;
import com.minedu.planificacion.diploma.diploma_backend.application.services.DiplomaService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.DepartamentosEntity;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/diplomas")
@AllArgsConstructor
public class DiplomaController {

	private static final String SUBSCRIPTION_TOPIC_KEY = "subscriptionTopic";

	private DiplomaService diplomaService;

	@GetMapping("/distritos/{id}/resumen")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseModel<DistritoDiplomasResumenDto>> obtenerResumenDistrito(
			@PathVariable("id") Long idDistrito) {

		DistritoDiplomasResumenDto resumen = diplomaService.obtenerResumenDiplomasPorDistrito(idDistrito);
		if (resumen == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
					ResponseModel.error("No existe información de diplomas para el distrito solicitado",
							HttpStatus.NOT_FOUND.value()));
		}
		return ResponseEntity.ok(ResponseModel.exito("Resumen de diplomas obtenido exitosamente", resumen));

	}

	/**
	 * Endpoints para generar diplomas de forma sincrona o asincrona.
	 *
	 */
	@PostMapping("/generate/rude/{codigoRude}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<WorkerRequestDto> postGenerateDiplomaByCodigoRude(@PathVariable String codigoRude) {

		List<DiplomaGenerateDto> diplomas = diplomaService.getDatosDiplomaByCodigoRude(codigoRude);
		if (diplomas == null || diplomas.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
		}
		WorkerRequestDto.LoteRequestInfo loteInfo = new WorkerRequestDto.LoteRequestInfo();
		// REGLAS: todos los lotes seran de un solo distrito en cada request
		Long idDistrito = diplomas.get(0).getDistrito();
		loteInfo.setIdDistrito(idDistrito);
		// por tanto solo de un departamento a la vez
		DepartamentosEntity departamento = diplomaService.getDepartamentoByDistrito(idDistrito);
		Long idDepartamento = departamento != null ? departamento.getIdDepartamento() : null;
		loteInfo.setIdDepartamento(idDepartamento);
		loteInfo.setCodSieUe(diplomas.get(0).getCodigoRue());

		WorkerRequestDto workerReqDto = new WorkerRequestDto();
		workerReqDto.setDiplomas(diplomas);
		workerReqDto.setLoteRequestInfo(loteInfo);

		diplomaService.requestGenerateDiplomaSync(workerReqDto);
		return ResponseEntity.ok(workerReqDto);

	}

	@PostMapping("/generate/paralelo/{codigoSieUE}/{paralelo}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseModel<Map<String, Object>>> postGenerateDiplomaByCodigoSieUEParalelo(
			@PathVariable Long codigoSieUE,
			@PathVariable String paralelo, Authentication authentication) {

		List<DiplomaGenerateDto> diplomas = diplomaService.getDatosDiplomaByCodigoSieUEParalelo(codigoSieUE, paralelo);
		if (diplomas == null || diplomas.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
		}

		WorkerRequestDto.LoteRequestInfo loteInfo = new WorkerRequestDto.LoteRequestInfo();
		// REGLAS: todos los lotes seran de un solo distrito en cada request
		Long idDistrito = diplomas.get(0).getDistrito();
		loteInfo.setIdDistrito(idDistrito);
		// por tanto solo de un departamento a la vez
		DepartamentosEntity departamento = diplomaService.getDepartamentoByDistrito(idDistrito);
		Long idDepartamento = departamento != null ? departamento.getIdDepartamento() : null;
		loteInfo.setIdDepartamento(idDepartamento);
		loteInfo.setCodSieUe(codigoSieUE);

		WorkerRequestDto workerReqDto = new WorkerRequestDto();
		workerReqDto.setDiplomas(diplomas);
		workerReqDto.setLoteRequestInfo(loteInfo);

		String username = authentication.getName();
		String jobId = diplomaService.initiateMassiveDiplomaGenerationAsync(workerReqDto, username);

		return ResponseEntity.accepted()
				.body(ResponseModel.exito("El proceso de generación de diplomas ha comenzado en segundo plano.", Map.of(
						"jobId", jobId,
						"message", "El proceso de generación de diplomas ha comenzado en segundo plano.")));

	}

	@PostMapping("/generate/codigo-sieue/{codigoSieUE}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseModel<Map<String, Object>>> postGenerateDiplomaByCodigoSieUE(
			@PathVariable Long codigoSieUE, Authentication authentication) {

		List<DiplomaGenerateDto> diplomas = diplomaService.getDatosDiplomaByCodigoSieUE(codigoSieUE);
		if (diplomas == null || diplomas.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
		}

		WorkerRequestDto.LoteRequestInfo loteInfo = new WorkerRequestDto.LoteRequestInfo();
		// REGLAS: todos los lotes seran de un solo distrito en cada request
		Long idDistrito = diplomas.get(0).getDistrito();
		loteInfo.setIdDistrito(idDistrito);
		// por tanto solo de un departamento a la vez
		DepartamentosEntity departamento = diplomaService.getDepartamentoByDistrito(idDistrito);
		Long idDepartamento = departamento != null ? departamento.getIdDepartamento() : null;
		loteInfo.setIdDepartamento(idDepartamento);
		loteInfo.setCodSieUe(codigoSieUE);

		WorkerRequestDto workerReqDto = new WorkerRequestDto();
		workerReqDto.setDiplomas(diplomas);
		workerReqDto.setLoteRequestInfo(loteInfo);

		String username = authentication.getName();
		String jobId = diplomaService.initiateMassiveDiplomaGenerationAsync(workerReqDto, username);

		return ResponseEntity.accepted()
				.body(ResponseModel.exito("El proceso de generación de diplomas ha comenzado en segundo plano.", Map.of(
						"jobId", jobId,
						"message", "El proceso de generación de diplomas ha comenzado en segundo plano.")));

	}

	@PostMapping("/generate/distrito/{codigoDistrito}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseModel<Map<String, Object>>> postGenerateDiplomaByDistrito(
			@PathVariable Long codigoDistrito, Authentication authentication) {

		List<DiplomaGenerateDto> diplomas = diplomaService.getDatosDiplomaByDistrito(codigoDistrito);
		if (diplomas == null || diplomas.isEmpty()) {
			log.warn("No se encontraron diplomas para generar en el distrito: {}", codigoDistrito);
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(ResponseModel.error("No se encontraron diplomas para generar", HttpStatus.NOT_FOUND.value()));
		}

		// Obtener departamento
		DepartamentosEntity departamento = diplomaService.getDepartamentoByDistrito(codigoDistrito);
		Long idDepartamento = departamento != null ? departamento.getIdDepartamento() : null;

		// Crear lote de impresión
		LoteInfo loteInfo = new LoteInfo();
		loteInfo.setDescripcion("Generación masiva de diplomas - Distrito " + codigoDistrito);
		loteInfo.setIdDistrito(codigoDistrito);
		loteInfo.setIdDepartamento(idDepartamento);
		loteInfo.setUsuarioRegistro(authentication.getName());
		loteInfo.setEstado(1L);
		loteInfo.setCantidad(diplomas.size());
		Long idLote = diplomaService.createLoteImpresion(loteInfo);

		// Asignar idLote a cada diploma para procesamiento distribuido
		diplomas.forEach(diploma -> diploma.setIdLote(idLote));
		log.info("Lote {} creado con {} diplomas para distrito {}", idLote, diplomas.size(), codigoDistrito);

		// Preparar request para worker
		WorkerRequestDto.LoteRequestInfo requestInfo = new WorkerRequestDto.LoteRequestInfo();
		requestInfo.setIdDistrito(codigoDistrito);
		requestInfo.setIdDepartamento(idDepartamento);
		requestInfo.setIdLote(idLote);

		WorkerRequestDto workerReqDto = new WorkerRequestDto();
		workerReqDto.setDiplomas(diplomas);
		workerReqDto.setLoteRequestInfo(requestInfo);

		// Iniciar generación asíncrona
		String jobId = diplomaService.initiateMassiveDiplomaGenerationAsync(workerReqDto, authentication.getName());

		return ResponseEntity.accepted()
				.body(ResponseModel.exito("Generación de diplomas iniciada", Map.of(
						"jobId", jobId,
						"loteId", idLote,
						"cantidad", diplomas.size(),
						"distrito", codigoDistrito)));
	}

	/**
	 ** Endpoints para firmar diplomas de forma sincrona o asincrona.
	 */
	@PostMapping("/firma/rude/{codigoRude}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseModel<Map<String, Object>>> postSignDiplomaByCodigoRude(
			@PathVariable String codigoRude, @RequestBody VerifySoftkeyPinRequest pin, Authentication authentication) {

		String username = authentication.getName();
		String jobId = diplomaService.enviarDiplomaFirmaPorCodigoRudeAsync(codigoRude, username, pin.getPin());

		return ResponseEntity.accepted()
				.body(ResponseModel.exito("El proceso de firma de diplomas ha comenzado.", Map.of(
						"jobId", jobId,
						"message", "El proceso de firma del diploma ha finalizado",
						SUBSCRIPTION_TOPIC_KEY, "/topic/firma-progress/" + username)));
	}

	@PostMapping("/firma/distrito/{codigoDistrito}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseModel<Map<String, Object>>> postSignDiplomaByDistrito(
		@PathVariable Long codigoDistrito,
		@RequestBody VerifySoftkeyPinRequest pin,
		Authentication authentication
	) {

		String username = authentication.getName();
		String jobId = diplomaService.enviarDiplomasFirmaPorCodigoDistritoAsync(codigoDistrito, username, pin.getPin());
		// Devolvemos el ID del trabajo para que el frontend pueda suscribirse a las
		// notificaciones
		return ResponseEntity.accepted()
				.body(ResponseModel.exito("El proceso de firma de diplomas ha comenzado.", Map.of(
						"jobId", jobId,
						"message", "El proceso de firma de diplomas ha comenzado. Serás notificado sobre el progreso.",
						SUBSCRIPTION_TOPIC_KEY, "/topic/firma-progress/" + username)));
	}

	/**
	 ** Endpoints para descargar diplomas generados en formato ZIP.
	 */
	@PostMapping("/descargar/unidad-educativa/{idUnidadEducativa}/zip")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<Map<String, String>> descargarDiplomaPorUnidadEducativa(
			@PathVariable Long idUnidadEducativa, Authentication authentication) {

		String username = authentication.getName();
		String jobId = diplomaService.descargarZipDiplomasGeneradosAsync(idUnidadEducativa, 0L, username);
		// Devolvemos el ID del trabajo para que el frontend pueda suscribirse a las
		// notificaciones
		return ResponseEntity.accepted().body(Map.of(
				"jobId", jobId,
				"message", "El proceso de generación del ZIP ha comenzado. Serás notificado cuando esté listo.",
				SUBSCRIPTION_TOPIC_KEY, "/topic/jobs-progress/" + username));

	}

	@PostMapping("/descargar/distrito/{idDistrito}/zip")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<Map<String, String>> descargarDiplomaPorDistrito(
			@PathVariable Long idDistrito, Authentication authentication) {

		String username = authentication.getName();
		String jobId = diplomaService.descargarZipDiplomasGeneradosAsync(0L, idDistrito, username);
		// Devolvemos el ID del trabajo para que el frontend pueda suscribirse a las
		// notificaciones
		return ResponseEntity.accepted().body(Map.of(
				"jobId", jobId,
				"message", "El proceso de generación del ZIP ha comenzado. Serás notificado cuando esté listo.",
				"subscriptionTopic", "/topic/jobs-progress/" + username));

	}

	/**
	 * genera reporte de codigos de verificacion de diplonmas por distrito
	 */
	@PostMapping("/generar/certificacion/{idDistrito}/pdf")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseModel<Map<String, Object>>> postGenerateCertificationReportByDistrito(
			@PathVariable Long idDistrito, Authentication authentication) {

		String username = authentication.getName();
		String jobId = diplomaService.generarCertificacionPorDistritoAsync(idDistrito, username);
		return ResponseEntity.accepted()
				.body(ResponseModel.exito("El proceso de generación de certificaciones ha comenzado.", Map.of(
						"jobId", jobId,
						"message",
						"El proceso de generación de certificaciones ha comenzado. Serás notificado sobre el progreso.",
						SUBSCRIPTION_TOPIC_KEY, "/topic/cert-progress/" + username)));
	}
}
