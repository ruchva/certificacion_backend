package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.BandejaReglaViewDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.CountEstudianteCodigoRudeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.DirectorProjection;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.EstudiantesDiplomaDocumentoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ListRudeEstudianteCodigoRueAndParaleloDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObservacionDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.BandejaService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.NotificacionesService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.TramiteEstadoService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.BandejaEstadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.DerivadoEstadoEstudianteModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.DerivadoEstadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.ports.EmailSenderPort;
import com.minedu.planificacion.diploma.diploma_backend.helpers.BandejaStringOrden;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.UsuarioEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.EstudianteInformacionMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.EstudiantesAliasMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.BandejaEstadoRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.BandejaReglaRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.BandejasCountRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.BandejasListRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.EstudiantesRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.ObservacionRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.TramiteRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UsuarioRepository;
import com.minedu.planificacion.diploma.diploma_backend.presentation.requests.ObservacionMensajeRequest;
import com.minedu.planificacion.diploma.diploma_backend.shared.Utils;
import com.minedu.planificacion.diploma.diploma_backend.shared.security.AuthenticationFacade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Servicio para manejo de bandejas
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BandejaServiceImpl implements BandejaService {

	private final BandejaEstadoRepository bandejaEstadoRepository;
	private final BandejasCountRepository bandejasCountRepository;
	private final BandejasListRepository bandejasListRepository;
	private final ObservacionRepository observacionRepository;
	private final UsuarioRepository usuarioRepository;
	private final TramiteRepository tramiteRepository;
	private final TramiteEstadoService tramiteEstadoService;
	private final EstudiantesRepository estudiantesRepository;
	private final NotificacionesService notificacionesService;
	private final EmailSenderPort emailSender;
	private final AuthenticationFacade authenticationFacade;
	private final BandejaReglaRepository bandejaReglaRepository;

	private final EstudianteInformacionMapper estudianteInformacionMapper;

	@Override
	public BandejaEstadoModel bandejasEstados(
		int codigoRue,
		String bandejaEstado,
		String paralelo,
		int limite,
		int pagina,
		String busqueda,
		String busquedaTipo,
		String orden,
		Integer gestion
	) {
		return bandejasEstados(
			codigoRue,
			bandejaEstado,
			paralelo,
			limite,
			pagina,
			busqueda,
			busquedaTipo,
			orden,
			gestion,
			false
		);
	}

	@Override
	public BandejaEstadoModel bandejasEstados(
		int codigoRue,
		String bandejaEstado,
		String paralelo,
		int limite,
		int pagina,
		String busqueda,
		String busquedaTipo,
		String orden,
		Integer gestion,
		Boolean esRezagado
	) {
		busquedaTipo = EstudiantesAliasMapper.getValue(busquedaTipo);
		String[] ordenEstudiantes = BandejaStringOrden.separarOrden(BandejaStringOrden.revisar(orden));
		String column = EstudiantesAliasMapper.getValue(ordenEstudiantes[0]);
		String order = ordenEstudiantes[1];

		int inicio = ((pagina * limite) - limite);
		CountEstudianteCodigoRudeDto count = null;

		String rol = authenticationFacade.getCurrentRole().orElse("");

		List<BandejaReglaViewDto> reglas = bandejaReglaRepository.findReglasByRolAndBandeja(rol, bandejaEstado);
		List<String> estados = reglas.stream().map(BandejaReglaViewDto::getEstadoCodigo).filter(Objects::nonNull).distinct().collect(Collectors.toList());

		List<String> listaEstadoMatricula = reglas.stream().map(r -> Optional.ofNullable(r.getFiltroEstadoMatricula()).orElse("%")).distinct().collect(Collectors.toList());

		if (estados.size() > 0 && codigoRue > 0 && !paralelo.isEmpty() && !busqueda.isEmpty()) {
			count = bandejasCountRepository.countEstudianteEstadoAndCodigoRueAndParaleloAndBusqueda(estados, codigoRue, paralelo, busqueda, listaEstadoMatricula, busquedaTipo, gestion, esRezagado);
		} else if (estados.size() > 0 && codigoRue > 0 && !paralelo.isEmpty()) {
			count = bandejasCountRepository.countEstudianteEstadoAndCodigoRueAndParalelo(estados, codigoRue, paralelo, listaEstadoMatricula, gestion, esRezagado);
		} else if (estados.size() > 0 && codigoRue > 0 && !busqueda.isEmpty()) {
			count = bandejasCountRepository.countEstudianteEstadoAndCodigoRueAndBusqueda(estados, codigoRue, busqueda, listaEstadoMatricula, busquedaTipo, gestion, esRezagado);
		} else if (estados.size() > 0 && !busqueda.isEmpty()) {
			count = bandejasCountRepository.countEstudianteEstadoAndBusqueda(estados, busqueda, listaEstadoMatricula, busquedaTipo, gestion, esRezagado);
		} else if (estados.size() > 0 && codigoRue > 0) {
			count = bandejasCountRepository.countEstudianteEstadoAndCodigoRue(estados, codigoRue, listaEstadoMatricula, gestion, esRezagado);
		} else if (estados.size() > 0) {
			count = bandejasCountRepository.countEstudianteEstado(estados, listaEstadoMatricula, gestion, esRezagado);
		}

		Integer total = 0;
		if (count != null && count.getTotal() != null) {
			total = count.getTotal();
		}

		long fin = (long) Math.ceil((double) total / limite);

		List<EstudiantesDiplomaDocumentoDto> estudiantes = new ArrayList<>();

		if (estados.size() > 0 && codigoRue > 0 && !paralelo.isEmpty() && !busqueda.isEmpty()) {
			estudiantes = bandejasListRepository.listEstudianteEstadoAndCodigoRueAndParaleloAndBusqueda(estados, codigoRue, paralelo, busqueda, limite, inicio, listaEstadoMatricula, busquedaTipo, column, order, gestion, esRezagado);
		} else if (estados.size() > 0 && codigoRue > 0 && !paralelo.isEmpty()) {
			estudiantes = bandejasListRepository.listEstudianteEstadoAndCodigoRueAndParalelo(estados, codigoRue, paralelo, limite, inicio, listaEstadoMatricula, column, order, gestion, esRezagado);
		} else if (estados.size() > 0 && codigoRue > 0 && !busqueda.isEmpty()) {
			estudiantes = bandejasListRepository.listEstudianteEstadoAndCodigoRueAndBusqueda(estados, codigoRue, busqueda, limite, inicio, listaEstadoMatricula, busquedaTipo, column, order, gestion, esRezagado);
		} else if (estados.size() > 0 && !busqueda.isEmpty()) {
			estudiantes = bandejasListRepository.listEstudianteEstadoAndBusqueda(estados, busqueda, limite, inicio, listaEstadoMatricula, busquedaTipo, column, order, gestion, esRezagado);
		} else if (estados.size() > 0 && codigoRue > 0) {
			estudiantes = bandejasListRepository.listEstudianteEstadoAndCodigoRue(estados, codigoRue, limite, inicio, listaEstadoMatricula, column, order, gestion, esRezagado);
		} else if (estados.size() > 0) {
			estudiantes = bandejasListRepository.listEstudianteEstado(estados, limite, inicio, listaEstadoMatricula, column, order, gestion, esRezagado);
		}

		BandejaEstadoModel bandejaEstadoModel = new BandejaEstadoModel();
		bandejaEstadoModel.setNombre(String.join(",", estados));
		bandejaEstadoModel.setEstudiantes(estudiantes.stream().map(estudianteInformacionMapper::map).toList());
		bandejaEstadoModel.setRangoIndex("1-" + fin);
		bandejaEstadoModel.setTotalRegistros(total);
		bandejaEstadoModel.setTotalEstudiantes(total);
		bandejaEstadoModel.setHead(EstudiantesAliasMapper.getKeys());
		return bandejaEstadoModel;
	}

	public DerivadoEstadoEstudianteModel derivarBandejaEstudiante(String rude, String userName) {
		Optional<UsuarioEntity> userOptional = usuarioRepository.findByUsuario(userName);
		UsuarioEntity usuario = userOptional.get();

		DerivadoEstadoEstudianteModel estado = new DerivadoEstadoEstudianteModel();
		try {
			Integer modificado = tramiteRepository.updateEstado(
				rude,
				"JL",
				LocalDate.parse(Utils.fecha()),
				String.valueOf(usuario.getId())
			);
			estado.setModificados(modificado);
			estado.setMensaje((modificado != null && modificado > 0) ? "actualziado el RUDE:" + rude + " correctamente" : "no se modificao ningun registro");
		} catch (Exception e) {
			estado.setModificados(0);
			estado.setMensaje("error inesperado, verifique los datos");
		}

		return estado;
	}

	public DerivadoEstadoEstudianteModel derivarBandejaEstudianteDirector(String rude, String userName, String rol) {
		Optional<UsuarioEntity> userOptional = usuarioRepository.findByUsuario(userName);
		UsuarioEntity usuario = userOptional.get();

		DerivadoEstadoEstudianteModel estado = new DerivadoEstadoEstudianteModel();
		Integer modificado = null;
		try {
			String derivarNombre = Utils.getDerivarNombre(rol);
			switch (derivarNombre) {
				case "TL":
					modificado = tramiteRepository.updateEstado(
						rude,
						"TL",
						LocalDate.parse(Utils.fecha()),
						String.valueOf(usuario.getId())
					);
					estado.setModificados(modificado);
					break;

				case "JL":
					modificado = tramiteRepository.updateEstado(
						rude,
						"JL",
						LocalDate.parse(Utils.fecha()),
						String.valueOf(usuario.getId())
					);
					estado.setModificados(modificado);
					break;
			}
			estado.setMensaje((modificado != null && modificado > 0) ? "actualziado el RUDE:" + rude + " correctamente"
					: "no se modificao ningun registro");
		} catch (Exception e) {
			estado.setModificados(0);
			estado.setMensaje("error inesperado, verifique los datos");
		}

		return estado;
	}

	/**
	 * Deriva la bandeja según el rol del usuario
	 *
	 * @param codigoRue
	 * @param paralelo
	 * @param rol
	 * @return
	 */
	@Override
	public DerivadoEstadoModel derivarBandeja(int codigoRue, String paralelo, String rol) {
		DerivadoEstadoModel derivadoEstado = new DerivadoEstadoModel();

		List<ListRudeEstudianteCodigoRueAndParaleloDto> lista = new ArrayList<>();
		if (codigoRue > 0 && !paralelo.isEmpty()) {
			lista = bandejaEstadoRepository.listRudeEstudianteCodigoRueAndParalelo(codigoRue, paralelo);
		} else if (codigoRue > 0) {
			lista = bandejaEstadoRepository.listRudeEstudianteCodigoRue(codigoRue);
		}

		String derivarNombre = Utils.getDerivarNombre(rol);
		switch (derivarNombre) {
			case "TL":
				List<String> rudeListaCompleta = lista.stream().map(obj -> obj.getCodigoRude()).collect(Collectors.toList());

				List<String> rudeListaHabilitada = lista.stream()
					.filter(obj -> obj.getArchivoFotoDigitalEstado() && obj.getArchivoDeclaracionJuradaFirmadaEstado())
					.map(obj -> obj.getCodigoRude())
					.collect(Collectors.toList());

				List<String> rudeListaNoHabilitada = new ArrayList<>(rudeListaCompleta);
				rudeListaNoHabilitada.removeAll(rudeListaHabilitada);

				tramiteRepository.updateRudeEstudianteCodigoRude(rudeListaHabilitada, "TL", false);
				tramiteRepository.updateRudeEstudianteCodigoRude(rudeListaNoHabilitada, "RZ", true);

				derivadoEstado.setDerivados(rudeListaHabilitada);
				derivadoEstado.setRezagados(rudeListaNoHabilitada);

				break;
			case "JL":
				List<String> rudeListaHabilitadaJL = lista.stream()
					.filter(obj -> obj.getEstado().equals("TL"))
					.map(obj -> obj.getCodigoRude()).collect(Collectors.toList());
				List<String> observados = lista.stream()
					.filter(obj -> obj.getEstado().equals("OB"))
					.map(obj -> obj.getCodigoRude()).collect(Collectors.toList());

				tramiteRepository.updateRudeEstudianteCodigoRude(rudeListaHabilitadaJL, "JL", false);

				derivadoEstado.setDerivados(rudeListaHabilitadaJL);
				derivadoEstado.setRezagados(observados);
				break;

			default:
				break;
		}

		return derivadoEstado;
	}

	@Override
	public String marcarComoObservado(String codigoRude, Integer idObservacion,
			ObservacionMensajeRequest observacionMensaje, String idUser) {
		log.info("Iniciando marcarComoObservado para RUDE={}, idObservacion={}, observacionMensaje={}, idUser={}",
				codigoRude, idObservacion, observacionMensaje, idUser);

		try {
			if (idObservacion != null) {
				// * parte de observacion
				Optional<ObservacionDto> obs = observacionRepository.findById(idObservacion);
				if (obs.isEmpty()) {
					log.warn("No se encontró observación con id={}", idObservacion);
					return "El ID de Observación no existe";
				}
				ObservacionDto observacion = obs.get();
				log.info("Observación encontrada: tipo={}, id={}", observacion.getTipo(), observacion.getId());

				try {
					tramiteEstadoService.marcarComoObservado(
							codigoRude,
							observacion.getTipo(),
							observacion.getId(),
							idUser);
					log.info("Trámite marcado como observado correctamente para RUDE={}", codigoRude);
				} catch (Exception e) {
					log.error("Error al marcar trámite como observado para RUDE={}", codigoRude, e);
					return "El estudiante con RUDE: " + codigoRude + " - no está en estado válido para ser observado";
				}
				// * fin parte de observacion

			} else if (observacionMensaje != null) {
				try {
					tramiteEstadoService.marcarComoObservadoCustom(
							codigoRude,
							"custom",
							observacionMensaje.getObservacion(),
							idUser);
				} catch (Exception e) {
					log.error("Error al marcar trámite como observado custom para RUDE={}", codigoRude, e);
					return "El estudiante con RUDE: " + codigoRude + " - no se marco como observado";
				}
			} else {
				throw new RuntimeException("Error: Debes de tener una opcion");
			}

			// ? EMAIL
			DirectorProjection director = estudiantesRepository.findDirectorByCodigoRude(codigoRude);
			log.info("Resultado de búsqueda de director: {}", director);

			if (director != null) {
				Long idDirector = director.getId();
				// TODO: eliminar en después de pruebas piloto
				String correoDirector = "paolaojedaaliaga10@gmail.com";
				// String correoDirector = director.getCorreo();

				// Crear notificación
				try {
					notificacionesService.crearNotificacion(
							idDirector,
							"Observación de estudiante",
							"El estudiante con RUDE " + codigoRude + " fue observado. Revisa la observación.",
							"OBSERVACION");
					log.info("Notificación creada exitosamente para director id={}", idDirector);
				} catch (Exception e) {
					log.error("Error al crear notificación para el director con id={}", idDirector, e);
				}

				// Enviar correo
				Optional.ofNullable(correoDirector)
						.filter(c -> !c.isBlank())
						.ifPresentOrElse(c -> {
							try {
								String asunto = "Observación de estudiante - RUDE " + codigoRude;
								String cuerpo = emailSender.loadTemplate("email.html")
										.replace("{{rude}}", codigoRude)
										.replace("{{url}}", "http://diploma.test.minedu.gob.bo/");
								emailSender.send(c, asunto, cuerpo);
								log.info("Correo enviado exitosamente a {}", c);
							} catch (Exception e) {
								log.error("Error enviando correo al director con correo {}", c, e);
							}
						}, () -> log.warn("Director con ID {} no tiene correo registrado. No se enviará email.",
								idDirector));

			} else {
				log.warn("No se encontró director asociado al estudiante con RUDE={}", codigoRude);
			}

			log.info("Proceso completado correctamente para RUDE={}", codigoRude);
			return "Estudiante con RUDE: " + codigoRude + " fue observado correctamente";

		} catch (Exception e) {
			log.error("Error general al marcar estudiante como observado. RUDE={}", codigoRude, e);
			return "Ocurrió un error al marcar la observación";
		}
	}

	@Override
	public List<ObservacionDto> listarObservacionesPorTipo(String tipo) {
		return observacionRepository.listarPorTipo(tipo);
	}

	@Override
	public void updateBandejaEstado(String estado, String estadoAnterior, List<String> codigoRude) {
		tramiteRepository.updateBandejaEstado(codigoRude, estado, estadoAnterior);
	}
}
