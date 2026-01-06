package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObservacionDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.BandejaService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.impl.JwtServiceImpl;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.BandejaEstadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.DerivadoEstadoEstudianteModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.DerivadoEstadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.presentation.requests.ObservacionMensajeRequest;
import com.minedu.planificacion.diploma.diploma_backend.shared.Utils;
import com.minedu.planificacion.diploma.diploma_backend.shared.security.AuthenticationFacade;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/bandejas")
@RequiredArgsConstructor
@Slf4j
public class BandejaController {

	private final BandejaService bandejaService;
	private final JwtServiceImpl jwtService;
	private final AuthenticationFacade authenticationFacade;

	private static final String MENSAJE_DERIVADO = "derivado";
	private static final String ERROR_ID_USUARIO_NO_ENCONTRADO = "No se encontro el id del usuario";
	private static final String MENSAJE_LISTA_ESTUDIANTES = "Lista de estudiantes";
	private static final String MENSAJE_ACTUALIZADO = "actualizado correctamente";
	private static final String MENSAJE_OBSERVACIONES_OBTENIDAS = "Observaciones obtenidas con éxito";

	@GetMapping()
	public ResponseEntity<ResponseModel<BandejaEstadoModel>> getBandejas(
		@RequestParam(required = true, name = "codigoRue") int codigoRue,
		@RequestParam(required = false, name = "bandeja", defaultValue = "PC") String bandejaEstado,
		@RequestParam(required = false, defaultValue = "") String paralelo,
		@RequestParam(name = "limite", defaultValue = "10") Integer limite,
		@RequestParam(name = "pagina", defaultValue = "1") Integer pagina,
		@RequestParam(name = "busqueda", defaultValue = "") String busqueda,
		@RequestParam(name = "busqueda_tipo", defaultValue = "nombre") String busquedaTipo,
		@RequestParam(name = "orden", defaultValue = "nombre:asc") String orden,
		@RequestParam(name = "gestion", defaultValue = "", required = false) Optional<Integer> gestion,
		@RequestParam(name = "es_rezagado", defaultValue = "false", required = false) Boolean rezagado,
		Authentication authentication
	) {
		BandejaEstadoModel estado = bandejaService.bandejasEstados(
				codigoRue,
				bandejaEstado,
				paralelo,
				limite,
				pagina,
				busqueda.toLowerCase(),
				busquedaTipo.toLowerCase(),
				orden.toLowerCase(),
				gestion.isPresent() ? gestion.get() : Integer.valueOf(Utils.getAnio()),
				rezagado
			);
		return ResponseEntity.ok(ResponseModel.exito(MENSAJE_LISTA_ESTUDIANTES, estado));
	}

	@PostMapping("/derivar-bandejas")
	public ResponseEntity<ResponseModel<DerivadoEstadoModel>> derivarBandeja(
			@RequestParam(required = true, name = "codigoRue") int rue,
			@RequestParam(required = false, name = "paralelo", defaultValue = "") String paralelo,
			Authentication authentication) {

		String rol = authenticationFacade.getCurrentRole(authentication).orElse("");

		return ResponseEntity.ok(ResponseModel.exito(MENSAJE_DERIVADO, bandejaService.derivarBandeja(rue, paralelo, rol)));
	}

	@GetMapping("/derivar-bandejas/estudiante")
	public ResponseEntity<ResponseModel<DerivadoEstadoEstudianteModel>> derivarBandejaEstudiante(
		@RequestParam(required = true, name = "codigoRude") String rude,
		Authentication authentication
	) {

		String userName = authentication.getName();

		return ResponseEntity.ok(ResponseModel.exito(
			MENSAJE_DERIVADO,
			bandejaService.derivarBandejaEstudiante(rude, userName))
		);
	}

	@PostMapping("/derivar-bandejas/estudiante/{codigoRude}")
	public ResponseEntity<ResponseModel<DerivadoEstadoEstudianteModel>> derivarBandejaEstudianteDirector(
			@PathVariable String codigoRude,
			Authentication authentication) {
		String userName = authentication.getName();
		String rol = authenticationFacade.getCurrentRole(authentication).orElse("");

		return ResponseEntity.ok(ResponseModel.exito(MENSAJE_DERIVADO,
			bandejaService.derivarBandejaEstudianteDirector(codigoRude, userName, rol))
		);
	}

	/*
	 * Cambio de estado del tecnico de legalizaciones
	 * de TL a OD
	 * (solo para cambio de ese estado)
	 */
	@PostMapping("/tecnico/observar/{codigoRude}")
	public ResponseEntity<ResponseModel<String>> marcarComoObservadoTecnico(
		HttpServletRequest request,
		@PathVariable String codigoRude,
		@RequestParam(required = false) Integer idObservacion,
		@RequestBody(required = false) ObservacionMensajeRequest observacionCustom
	) {
		String idUser = null;

		// 1. idrol, idusuario del token JWT, login activo
		final String authHeader = request.getHeader("Authorization");
		if (authHeader != null && authHeader.startsWith("Bearer ")) {
			String jwt = authHeader.substring(7);
			Map<String, Object> claims = jwtService.extraeClaims(jwt);
			idUser = (String) claims.get("id");
		}

		if (idUser == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ResponseModel.error(
					ERROR_ID_USUARIO_NO_ENCONTRADO,
					HttpStatus.NOT_FOUND.value()));
		}

		String mensaje = bandejaService.marcarComoObservado(codigoRude.trim(), idObservacion, observacionCustom ,idUser);

		return ResponseEntity.ok(ResponseModel.exito(MENSAJE_ACTUALIZADO, mensaje));
	}

	@GetMapping("/observaciones")
	public ResponseEntity<ResponseModel<List<ObservacionDto>>> listarObservaciones(
			@RequestParam(required = false, defaultValue = "dip") String tipo) {
		return ResponseEntity.ok(ResponseModel.exito(
				MENSAJE_OBSERVACIONES_OBTENIDAS,
				bandejaService.listarObservacionesPorTipo(tipo.trim())));
	}
}
