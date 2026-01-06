package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.CargaDocumentoFirmadoRezagadoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.VerifySoftkeyPinRequest;
import com.minedu.planificacion.diploma.diploma_backend.application.services.RezagadosDiplomasService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.RezagadosDocumentosService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.RezagadosService;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.TipoCargaArchivosEnum;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.BandejaEstadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.RezagadosCambioEstadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.RezagadosDerivadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UrlModel;
import com.minedu.planificacion.diploma.diploma_backend.shared.security.AuthenticationFacade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/rezagados")
@RequiredArgsConstructor
@Slf4j
public class RezagadosController {
	private final RezagadosService rezagadosService;
	private final RezagadosDocumentosService rezagadosDocumentosService;
	private final AuthenticationFacade authenticationFacade;
	private final RezagadosDiplomasService rezagadosDiplomasService;

	private static final String MENSAJE_DERIVADO = "derivado";
	private static final String ERROR_RUDE_ESTUDIANTE = "No se encontro el RUDE del estudiante";
	private static final String MENSAJE_LISTA_ESTUDIANTES = "Lista de estudiantes rezagados";
	private static final String MENSAJE_ACTUALIZADO = "actualizado correctamente";
	private static final String MENSAJE_OBSERVACIONES_OBTENIDAS = "Observaciones obtenidas con éxito";

	private static final String SUBSCRIPTION_TOPIC_KEY = "subscriptionTopic";

	@GetMapping("")
	public ResponseEntity<ResponseModel<BandejaEstadoModel>> getBandejas(
		@RequestParam(required = false, name = "codigoRue") Integer codigoRue,
		@RequestParam(required = false, name = "codigoDepartamento") Integer codigoDepartamento,
		@RequestParam(required = false, name = "bandeja", defaultValue = "") String bandejaEstado,
		@RequestParam(required = false, name = "paralelo", defaultValue = "") String paralelo,
		@RequestParam(name = "limite", defaultValue = "10") Integer limite,
		@RequestParam(name = "pagina", defaultValue = "1") Integer pagina,
		@RequestParam(name = "busqueda", defaultValue = "") String busqueda,
		@RequestParam(name = "busqueda_tipo", defaultValue = "nombre") String busquedaTipo,
		@RequestParam(name = "orden", defaultValue = "nombre:asc") String orden,
		@RequestParam(name = "gestion", defaultValue = "", required = false) Optional<Integer> gestion,
		@RequestParam(name = "rezagado", defaultValue = "true", required = false) Optional<Boolean> rezagado,
		Authentication authentication
	) {
		BandejaEstadoModel estado = rezagadosService.bandejasEstados(
			codigoRue,
			codigoDepartamento,
			bandejaEstado.isEmpty() ? null : bandejaEstado,
			paralelo.isEmpty() ? null : paralelo,
			limite,
			pagina,
			busqueda.isEmpty() ? null : busqueda.toLowerCase(),
			busquedaTipo.toLowerCase(),
			orden.toLowerCase(),
			gestion.isPresent() ? gestion.get() : null,
			rezagado.isPresent() ? rezagado.get() : true
		);
		return ResponseEntity.ok(ResponseModel.exito(MENSAJE_LISTA_ESTUDIANTES, estado));
	}

	@GetMapping("/estudiantes/count")
	public ResponseEntity<ResponseModel<Map<String, Object>>> getBandejasContador(
		@RequestParam(required = false, name = "codigoRue") Integer codigoRue,
		@RequestParam(required = false, name = "codigoDepartamento") Integer codigoDepartamento,
		@RequestParam(required = false, name = "bandeja", defaultValue = "") String bandejaEstado,
		@RequestParam(required = false, name = "paralelo", defaultValue = "") String paralelo,
		@RequestParam(name = "limite", defaultValue = "1000") Integer limite,
		@RequestParam(name = "pagina", defaultValue = "1") Integer pagina,
		@RequestParam(name = "busqueda", defaultValue = "") String busqueda,
		@RequestParam(name = "busqueda_tipo", defaultValue = "nombre") String busquedaTipo,
		@RequestParam(name = "orden", defaultValue = "nombre:asc") String orden,
		@RequestParam(name = "gestion", defaultValue = "", required = false) Optional<Integer> gestion,
		@RequestParam(name = "rezagado", defaultValue = "true", required = false) Optional<Boolean> rezagado,
		Authentication authentication
	) {
		BandejaEstadoModel estado = rezagadosService.bandejasEstados(
			codigoRue,
			codigoDepartamento,
			bandejaEstado.isEmpty() ? null : bandejaEstado,
			paralelo.isEmpty() ? null : paralelo,
			limite,
			pagina,
			busqueda.isEmpty() ? null : busqueda.toLowerCase(),
			busquedaTipo.toLowerCase(),
			orden.toLowerCase(),
			gestion.isPresent() ? gestion.get() : null,
			rezagado.isPresent() ? rezagado.get() : true
		);

		Map<String, Object> estadoContador = Map.of(
			"totalRezagados", estado.getEstudiantes() != null ? estado.getEstudiantes().size() : 0
		);
		return ResponseEntity.ok(ResponseModel.exito(MENSAJE_LISTA_ESTUDIANTES, estadoContador));
	}

	@GetMapping("/documentos/declaracion-jurada-revision-tramites/estudiante/{codigoRude}")
	public ResponseEntity<ResponseModel<UrlModel>> declaracionJuradaDirector(
		@PathVariable(name = "codigoRude", required = true) String codigoRude,
		Authentication authentication
	) {
		try {
			String usuario = authentication.getName();
			String rol = authenticationFacade.getCurrentRole(authentication).orElse("");

			return ResponseEntity.ok(ResponseModel.exito(
				"Generado correctamente",
				rezagadosDocumentosService.generarDocumentoActaAutorizacionDirector(codigoRude)
			));
		} catch (Exception e) {
			return ResponseEntity.ok(ResponseModel.error(ERROR_RUDE_ESTUDIANTE, 404));
		}
	}

	@PostMapping(value = "/cargar-declaracion-jurada-revision-tramites", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ResponseModel<UrlModel>> cargarDeclaracionJuradaRevisionTramites(
		@RequestParam TipoCargaArchivosEnum tipo,
		@RequestPart("datos") CargaDocumentoFirmadoRezagadoDto datos,
		@RequestPart("archivo") MultipartFile archivo,
		Authentication authentication
	) {
		try {
			String usuario = authentication.getName();
			String rol = authenticationFacade.getCurrentRole(authentication).orElse("");

			return ResponseEntity.status(HttpStatus.OK).body(ResponseModel.exito(
				"archivo",
				rezagadosDocumentosService.cargarDeclaracionJuradaRevisionTramites(usuario, rol, tipo, datos, archivo)
			));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.OK).body(ResponseModel.error("Error al cargar el archivo", HttpStatus.NOT_FOUND.value()));
		}
	}
	
	@GetMapping("/derivar/estudiante/{codigoRude}")
	public ResponseEntity<ResponseModel<RezagadosDerivadoModel>> derivarEstudianteIndividualmente(
		@PathVariable(name = "codigoRude", required = true) String codigoRude,
		Authentication authentication
	) {
		try {
		   String usuario = authentication.getName();
		   String rol = authenticationFacade.getCurrentRole(authentication).orElse("");

			return ResponseEntity.ok(ResponseModel.exito(
				MENSAJE_DERIVADO,
				rezagadosService.derivarEstudiante(usuario, rol ,codigoRude)
			));
		} catch (Exception e) {
			return ResponseEntity.ok(ResponseModel.error(ERROR_RUDE_ESTUDIANTE, 404));
		}
	}

	@GetMapping("/cambio-estado")
	public ResponseEntity<ResponseModel<RezagadosCambioEstadoModel>> getBandejasCambioEstado(
		@RequestParam(name = "codigoRude", defaultValue = "") String codigoRude,
		Authentication authentication
	) {
		try {
			return ResponseEntity.ok(ResponseModel.exito(MENSAJE_ACTUALIZADO, rezagadosService.cambioEstado(codigoRude)));
		} catch (Exception e) {
			return ResponseEntity.ok(ResponseModel.error(ERROR_RUDE_ESTUDIANTE, 404));
		}
	}

	@GetMapping("/documentos/acta-autorizacion-emision-diplomas/estudiante/{codigoRude}")
	public ResponseEntity<ResponseModel<UrlModel>> generarDocumentoActaAutorizacion(
		@PathVariable("codigoRude") String codigoRude,
		Authentication authentication
	) {
		try {
			return ResponseEntity.ok(ResponseModel.exito(
				MENSAJE_ACTUALIZADO,
				rezagadosDocumentosService.generarDocumentoActaAutorizacion(codigoRude)
			));
		} catch (Exception e) {
			return ResponseEntity.ok(ResponseModel.error(ERROR_RUDE_ESTUDIANTE, 404));
		}
	}

	@PostMapping(value = "/cargar-acta-rezagado", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ResponseModel<UrlModel>> cargarActaFirmadaDigitalmenteRezagado(
		@RequestParam TipoCargaArchivosEnum tipo,
		@RequestPart("datos") CargaDocumentoFirmadoRezagadoDto datos,
		@RequestPart("archivo") MultipartFile archivo,
		Authentication authentication
	) {
		try {
			String usuario = authentication.getName();
			String rol = authenticationFacade.getCurrentRole(authentication).orElse("");

			return ResponseEntity.status(HttpStatus.OK).body(ResponseModel.exito(
				"archivo",
				rezagadosDocumentosService.cargarArchivoActaRezagado(usuario, rol, tipo, datos, archivo)
			));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.OK).body(ResponseModel.error("Error al cargar el archivo", HttpStatus.NOT_FOUND.value()));
		}
	}

	@PostMapping("/generar-diploma/estudiante/{codigoRude}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseModel<Map<String, Object>>> postGenerateDiplomaByDistrito(
		@PathVariable String codigoRude,
		Authentication authentication
	) {
		Map<String, Object> diploma = rezagadosService.generarDiplomaPorEstudiante(authentication, codigoRude);
		return ResponseEntity.accepted().body(ResponseModel.exito("Generacion de diplomas iniciada", diploma));
	}

	@PostMapping("/firma/distrito/{codigoDistrito}/estudiante/{codigoRude}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ResponseModel<Map<String, Object>>> postSignDiplomaByDistrito(
		@PathVariable int codigoDistrito,
		@PathVariable String codigoRude,
		@RequestBody VerifySoftkeyPinRequest pin,
		Authentication authentication
	) {
		String usuario = authentication.getName();
		String jobId = rezagadosDiplomasService.enviarDiplomasFirmaPorCodigoDistritoAsync(codigoDistrito, codigoRude, usuario, pin.getPin());

		UrlModel url = rezagadosService.obtenerDiplomaFirmado(codigoRude);

		// Devolvemos el ID del trabajo para que el frontend pueda suscribirse a las
		// notificaciones
		return ResponseEntity.accepted().body(
			ResponseModel.exito(
				"El proceso de firma de diplomas ha comenzado.",
				Map.of(
					"jobId", jobId,
					"message","El proceso de firma de diplomas ha comenzado. Serás notificado sobre el progreso.",
					SUBSCRIPTION_TOPIC_KEY, "/topic/firma-progress/" + usuario,
					"url", url.getUrl(),
					"nombreArchivo", url.getNombreArchivo(),
					"pathArchivo", url.getPathArchivo()
				)
			)
		);
	}
}
