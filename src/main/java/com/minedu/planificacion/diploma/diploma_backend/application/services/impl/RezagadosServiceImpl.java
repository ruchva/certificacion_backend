package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.BandejaReglaViewDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.DiplomaGenerateDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.EstudiantesDiplomaDocumentoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosCambioEstadoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosCountEstudianteEstadoAndCodigoRueAndParaleloAndBusquedaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosListaUsuariosDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosTramitesListaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.WorkerRequestDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.DiplomaService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.NotificacionesService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.RezagadosService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.StorageService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.BandejaEstadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.RezagadosCambioEstadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.RezagadosDerivadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UrlModel;
import com.minedu.planificacion.diploma.diploma_backend.helpers.BandejaStringOrden;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.EstudianteInformacionMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.EstudiantesAliasMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.BandejaReglaRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.RezagadosCountRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.RezagadosDocumentosRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.RezagadosListRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.RezagadosListaUsuariosRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.RezagadosRepository;
import com.minedu.planificacion.diploma.diploma_backend.shared.security.AuthenticationFacade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RezagadosServiceImpl implements RezagadosService {
	private final RezagadosCountRepository rezagadosCountRepository;
	private final RezagadosListRepository rezagadosListRepository;
	private final NotificacionesService notificacionesService;
	private final AuthenticationFacade authenticationFacade;
	private final BandejaReglaRepository bandejaReglaRepository;
	private final RezagadosListaUsuariosRepository rezagadosListaUsuariosRepository;
	private final RezagadosDocumentosRepository rezagadosDocumentosRepository;
	private final DiplomaService diplomaService;

	private final StorageService storageService;

	private final EstudianteInformacionMapper estudianteInformacionMapper;

	@Value("${app.s3.bucket-name}")
    private String BUCKET_NAME;

	@Autowired
	private RezagadosRepository rezagadosRepository;

	@Override
	public BandejaEstadoModel bandejasEstados(
			Integer codigoRue,
			Integer codigoDepartamento,
			String bandejaEstado,
			String paralelo,
			int limite,
			int pagina,
			String busqueda,
			String busquedaTipo,
			String orden,
			Integer gestion,
			Boolean esRezagado) {
		busquedaTipo = EstudiantesAliasMapper.getValue(busquedaTipo);
		String[] ordenEstudiantes = BandejaStringOrden.separarOrden(BandejaStringOrden.revisar(orden));
		String column = EstudiantesAliasMapper.getValue(ordenEstudiantes[0]);
		String order = ordenEstudiantes[1];

		int inicio = ((pagina * limite) - limite);

		String rol = authenticationFacade.getCurrentRole().orElse("");

		List<BandejaReglaViewDto> reglas = bandejaReglaRepository.findReglasByRolAndBandeja(rol, bandejaEstado);
		List<String> estados = new ArrayList<>();

		switch (rol) {
			case "DIR":
				estados.add("PC");
				estados.add("RZ");
				estados.add("TL");
				estados.add("OD");
				break;

			case "TECSDE":
				estados.add("TL");
				estados.add("JL");
				estados.add("OD");
				break;

			case "RESLEG":
				estados.add("JL");
				estados.add("DP");
				break;

			case "DDEP":
				estados.add("DP");
				estados.add("DG");
				break;
		}

		List<String> listaEstadoMatricula = reglas.stream()
				.map(r -> Optional.ofNullable(r.getFiltroEstadoMatricula()).orElse("%")).distinct()
				.collect(Collectors.toList());

		RezagadosCountEstudianteEstadoAndCodigoRueAndParaleloAndBusquedaDto count;
		count = rezagadosCountRepository.countEstudianteEstadoAndCodigoRueAndParaleloAndBusqueda(
				estados,
				codigoRue,
				codigoDepartamento,
				paralelo,
				busqueda,
				listaEstadoMatricula,
				busquedaTipo,
				gestion,
				esRezagado);

		Integer total = 0;
		if (count != null && count.getTotal() != null) {
			total = count.getTotal();
		}

		long fin = (long) Math.ceil((double) total / limite);

		List<EstudiantesDiplomaDocumentoDto> estudiantes = new ArrayList<>();

		estudiantes = rezagadosListRepository.listEstudianteEstadoAndCodigoRueAndParaleloAndBusqueda(
				estados,
				codigoRue,
				codigoDepartamento,
				paralelo,
				busqueda,
				limite,
				inicio,
				listaEstadoMatricula,
				busquedaTipo,
				column,
				order,
				gestion,
				esRezagado);

		BandejaEstadoModel bandejaEstadoModel = new BandejaEstadoModel();
		bandejaEstadoModel.setNombre(String.join(",", estados));
		bandejaEstadoModel.setEstudiantes(estudiantes.stream().map(estudianteInformacionMapper::map).toList());
		bandejaEstadoModel.setRangoIndex("1-" + fin);
		bandejaEstadoModel.setTotalRegistros(total);
		bandejaEstadoModel.setTotalEstudiantes(total);
		bandejaEstadoModel.setHead(EstudiantesAliasMapper.getKeys());
		return bandejaEstadoModel;
	}

	@Override
	public RezagadosCambioEstadoModel cambioEstado(String codigoRude) {
		RezagadosCambioEstadoDto dto = rezagadosRepository.actualizar(codigoRude, "PC", LocalDateTime.now());
		RezagadosCambioEstadoModel model = new RezagadosCambioEstadoModel();
		model.setCodigoRude(dto.getCodigoRude());
		model.setEstado(dto.getEstado());
		model.setFechaModificacion(dto.getFechaModificacion());
		model.setEsRezagado(dto.getEsRezagado());
		return model;
	}

	@Override
	public RezagadosDerivadoModel derivarEstudiante(String usuario, String rol, String codigoRude) {
		RezagadosDerivadoModel derivadoEstado = new RezagadosDerivadoModel();

		RezagadosTramitesListaDto tramite = rezagadosRepository.tramiteEstadoCodigoRude(codigoRude);
		RezagadosTramitesListaDto registro = null;

		switch (rol) {
			case "DIR":
				registro = rezagadosRepository.actualizarEstadoBandejaCodigoRude(codigoRude, "TL", LocalDateTime.now(),
						tramite.getEstado());
				break;
			case "TECSDE":
				registro = rezagadosRepository.actualizarEstadoBandejaCodigoRude(codigoRude, "JL", LocalDateTime.now(),
						tramite.getEstado());
				break;
		}

		derivadoEstado.setCodigoRude(registro.getCodigoRude());
		derivadoEstado.setEstado(registro.getEstado());
		derivadoEstado.setFechaModificacion(registro.getFechaModificacion());
		derivadoEstado.setEsRezagado(registro.getEsRezagado());

		List<RezagadosListaUsuariosDto> listaUsuarios = rezagadosListaUsuariosRepository.listaUsuarios(codigoRude);

		try {
			for (RezagadosListaUsuariosDto u : listaUsuarios) {
				notificacionesService.crearNotificacion(
						u.getIdUsuario(),
						"Estudiante Rezagado",
						"El estudiante con RUDE " + codigoRude + " es rezagado.",
						"REZAGADO");
				log.info("Notificación creada exitosamente para director id={}", u.getIdUsuario());
			}

		} catch (Exception e) {
			log.error("Error al crear notificación para el TECNICO LEGALIZACION");
		}

		return derivadoEstado;
	}

	@Override
	public Map<String, Object> generarDiplomaPorEstudiante(Authentication usuario, String codigoRude) {
		List<DiplomaGenerateDto> diplomas = castDiplomasDto(rezagadosRepository.datosDiplomaEstudiante(codigoRude));

		Map<String, Object> estudiante = rezagadosDocumentosRepository.estudiante(codigoRude);

		Integer codigoDistrito = (Integer) estudiante.get("codigo_distrito");
		Integer codigoDepartamento = (Integer) estudiante.get("codigo_departamento");
		Integer codSieUe = (Integer) estudiante.get("cod_ue_id");

		Map<String, Object> loteInfo = rezagadosRepository.insertarLoteImpresion(
				"Generación masiva de diplomas - Distrito " + codigoDistrito,
				codigoDistrito,
				LocalDate.now(),
				usuario.getName(),
				1L,
				codSieUe,
				codigoDepartamento,
				diplomas.size(),
				0);

		Integer idLote = (Integer) loteInfo.get("id_lote");

		diplomas.forEach(d -> d.setIdLote(Long.valueOf(idLote)));

		WorkerRequestDto.LoteRequestInfo requestInfo = new WorkerRequestDto.LoteRequestInfo();
		requestInfo.setIdDistrito(Long.valueOf(codigoDistrito));
		requestInfo.setIdDepartamento(Long.valueOf(codigoDepartamento));
		requestInfo.setIdLote(Long.valueOf(idLote));
		requestInfo.setCodSieUe(Long.valueOf(codSieUe));

		WorkerRequestDto workerReqDto = new WorkerRequestDto();
		workerReqDto.setDiplomas(diplomas);
		workerReqDto.setLoteRequestInfo(requestInfo);

		String jobId = diplomaService.initiateMassiveDiplomaGenerationAsync(workerReqDto, usuario.getName());

		return Map.of(
				"jobId", jobId,
				"loteId", idLote,
				"cantidad", diplomas.size(),
				"distrito", codigoDistrito);
	}

	public List<DiplomaGenerateDto> castDiplomasDto(Map<String, Object> diplomas) {
		DiplomaGenerateDto diploma = new DiplomaGenerateDto();
		diploma.setSerie((String) diplomas.get("serie"));
		diploma.setDepartamento((String) diplomas.get("departamento"));
		diploma.setDistrito(Long.valueOf(String.valueOf(diplomas.get("distrito"))));
		diploma.setCodigoRue(Long.valueOf(String.valueOf(diplomas.get("codigoRue"))));
		diploma.setParalelo((String) diplomas.get("paralelo"));
		diploma.setCodigoRude((String) diplomas.get("codigoRude"));
		diploma.setEspecialidad((String) diplomas.get("especialidad"));
		diploma.setNombreCompleto((String) diplomas.get("nombreCompleto"));
		diploma.setLugarNacimiento((String) diplomas.get("lugarNacimiento"));
		diploma.setFechaNacimiento((String) diplomas.get("fechaNacimiento"));
		diploma.setCiudadEmision((String) diplomas.get("ciudadEmision"));
		diploma.setDiaEmision((String) diplomas.get("diaEmision"));
		diploma.setMesAnioEmision((String) diplomas.get("mesAnioEmision"));
		diploma.setCodigoBarras2((String) diplomas.get("codigoBarras2"));
		diploma.setFirma1((String) diplomas.get("firma1"));
		diploma.setIdTramite(Long.valueOf(String.valueOf(diplomas.get("idTramite"))));
		diploma.setCargo1((String) diplomas.get("cargo1"));
		diploma.setFotoPath((String) diplomas.get("fotoPath"));
		return List.of(diploma);
	}

	public UrlModel obtenerDiplomaFirmado(String codigoRude) {
		UrlModel url = new UrlModel();

		try {
			Thread.sleep(4000);

			Map<String, Object> diploma = rezagadosRepository.datosEstudianteDiplomaFirmado(codigoRude);

			if (diploma.get("url_diploma_firmado") != null) {
				url.setUrl(storageService.generateSignedUrl(BUCKET_NAME, (String) diploma.get("url_diploma_firmado"), 1));
				url.setNombreArchivo((String) diploma.get("diploma_generado"));
				url.setPathArchivo((String) diploma.get("url_diploma_firmado"));
			}

			return url;
		} catch (Exception e) {
			log.error("Error al obtener el diploma firmado para el RUDE: {}", codigoRude, e);
		}
		return url;
	}
}
