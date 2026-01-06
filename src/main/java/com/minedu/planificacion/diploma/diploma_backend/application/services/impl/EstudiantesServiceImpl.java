package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.nio.file.Paths;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.HistorialAcademicoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObservacionDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.EstudiantesService;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.TipoImagenEnum;
import com.minedu.planificacion.diploma.diploma_backend.domain.events.FotografiaCargadaEvent;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.EstudianteDocumentoEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.InformacionEstudianteProjection;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.EstudiantesRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.HistorialAcademicoRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.ObservacionRepository;
import com.minedu.planificacion.diploma.diploma_backend.shared.Utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/*
 * Implementación del servicio de estudiantes
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EstudiantesServiceImpl implements EstudiantesService {

	private final EstudiantesRepository estudiantesRepository;
	private final HistorialAcademicoRepository historialAcademicoRepository;
	private final ApplicationEventPublisher eventPublisher;
	private final ObservacionRepository observacionRepository;

	/*
	 * Obtiene la información de un estudiante por su codigoRude
	 *
	 * @param codigoRude
	 *
	 * @return InformacionEstudianteDto
	 */
	@Override
	public InformacionEstudianteDto informacionEstudianteById(String codigoRude) {
		InformacionEstudianteProjection estudianteProjection = estudiantesRepository.findEstudiantePorCodigoRude(codigoRude);

		InformacionEstudianteDto estudianteDto = new InformacionEstudianteDto();

		List<ObservacionDto> observacion = observacionRepository.findByCodigoRude(codigoRude);

		List<HistorialAcademicoDto> historialAcademico = historialAcademicoRepository.findHistorialAcademico(codigoRude);

		estudianteDto.setCodigoRude(estudianteProjection.getCodigoRude());
		estudianteDto.setApPaterno(estudianteProjection.getApPaterno());
		estudianteDto.setApMaterno(estudianteProjection.getApMaterno());
		estudianteDto.setNombre(estudianteProjection.getNombre());
		estudianteDto.setFechaNacimiento(Utils.formatearFechaAutomatica(estudianteProjection.getFechaNacimiento()));
		estudianteDto.setGenero(estudianteProjection.getGenero());
		estudianteDto.setCedula(estudianteProjection.getCedula());
		estudianteDto.setCedulaComplemento(estudianteProjection.getCedulaComplemento());
		estudianteDto.setDni(estudianteProjection.getDni());
		estudianteDto.setCodigoRue(estudianteProjection.getCodigoRue());
		estudianteDto.setParalelo(estudianteProjection.getParalelo());
		estudianteDto.setEstadoMatricula(estudianteProjection.getEstadoMatricula());

		estudianteDto.setArchivoFotoDigital(estudianteProjection.getArchivoFotoDigital());
		estudianteDto.setArchivoFotoDigitalEstado(estudianteProjection.getArchivoFotoDigitalEstado());
		estudianteDto.setArchivoDeclaracionJurada(estudianteProjection.getArchivoDeclaracionJurada());
		estudianteDto.setArchivoDeclaracionJuradaEstado(estudianteProjection.getArchivoDeclaracionJuradaEstado());

		estudianteDto.setArchivoDeclaracionJuradaFirmada(estudianteProjection.getArchivoDeclaracionJuradaFirmada());
		estudianteDto.setArchivoDeclaracionJuradaFirmadaEstado(estudianteProjection.getArchivoDeclaracionJuradaFirmadaEstado());

		estudianteDto.setCodigoRue(estudianteProjection.getCodigoRue());
		estudianteDto.setNombreUnidadEducativa(estudianteProjection.getNombreUnidadEducativa());
		estudianteDto.setNombreDepartamento(estudianteProjection.getNombreDepartamento());
		estudianteDto.setCodigoDepartamento(estudianteProjection.getCodigoDepartamento());
		estudianteDto.setCodigoDistrito(estudianteProjection.getCodigoDistrito());
		estudianteDto.setNombreDistrito(estudianteProjection.getNombreDistrito());

		estudianteDto.setNombreProvincia(estudianteProjection.getNombreProvincia());
		estudianteDto.setNombreLocalidad(estudianteProjection.getNombreLocalidad());
		estudianteDto.setPais(estudianteProjection.getPais());
		estudianteDto.setLugarNacimiento(estudianteProjection.getLugarNacimiento());

		estudianteDto.setHistorialAcademico(historialAcademico);
		estudianteDto.setEsObservado(!observacion.isEmpty());
		estudianteDto.setObservacion(observacion);

		estudianteDto.setContrastacionSereci(estudianteProjection.getContrastacionSereci());

		estudianteDto.setGestion(estudianteProjection.getGestion());

		return estudianteDto;
	}

	// Todo: Refactorizar este metodo, hay codigo repetido
	@Override
	public void updateDeclaracionJurada(String codigoRude, String filePath) {

		String tipo = TipoImagenEnum.DECLARACION_JURADA.getValor();
		boolean esActualizacion = existeDocumento(codigoRude, TipoImagenEnum.DECLARACION_JURADA);

		String archivo = Paths.get(filePath).getFileName().toString();
		if (esActualizacion) {
			estudiantesRepository.updateDocumento(codigoRude, tipo, filePath, archivo, "application/pdf", "ACTIVO");
			log.info("Documento {} actualizado para estudiante {}", tipo, codigoRude);
		} else {
			estudiantesRepository.insertDocumento(codigoRude, tipo, filePath, archivo, "application/pdf", "ACTIVO");
			log.info("Nuevo documento {} creado para estudiante {}", tipo, codigoRude);
		}

		log.info("Evento FotografiaCargadaEvent para declaracion jurada: {}", codigoRude);
		eventPublisher.publishEvent(new FotografiaCargadaEvent(this, codigoRude, tipo));
	}

	private boolean existeDocumento(String codigoRude, TipoImagenEnum tipo) {
		EstudianteDocumentoEntity documento = estudiantesRepository.findDocumentoPorTipo(codigoRude, tipo.getValor());
		return documento != null;
	}
}
