package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.EstudiantesDiplomaDocumentoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.HistorialAcademicoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObservacionDto;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.InformacionEstudianteModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.ObservacionRepository;
import com.minedu.planificacion.diploma.diploma_backend.shared.Utils;

@Component
public class EstudianteInformacionMapper {
    @Autowired
    private ObservacionRepository observacionRepository;

    public InformacionEstudianteModel map(EstudiantesDiplomaDocumentoDto e) {

        List<ObservacionDto> observaciones = observacionRepository.findByCodigoRude(e.getCodigoRude());

        List<HistorialAcademicoDto> historial = null;

        InformacionEstudianteModel model = new InformacionEstudianteModel();

        model.setCodigoRude(e.getCodigoRude());
        model.setApPaterno(e.getApPaterno());
        model.setApMaterno(e.getApMaterno());
        model.setNombre(e.getNombre());
        model.setFechaNacimiento(Utils.formatoFecha(e.getFechaNacimiento()));
        model.setGenero(e.getGenero());
        model.setCedula(e.getCedula());
        // model.setCedulaComplemento(e.getCedulaComplemento());
        model.setDni(String.valueOf(e.getDni()));
        model.setParalelo(e.getParalelo());
        model.setEstadoMatricula(e.getEstadoMatricula());

        model.setArchivoFotoDigital(e.getArchivoFotoDigital());
        model.setArchivoFotoDigitalEstado(e.getArchivoFotoDigitalEstado());
        model.setArchivoDeclaracionJurada(e.getArchivoDeclaracionJurada());
        model.setArchivoDeclaracionJuradaEstado(e.getArchivoDeclaracionJuradaEstado());
        model.setArchivoDeclaracionJuradaFirmada(e.getArchivoDeclaracionJuradaFirmada());
        model.setArchivoDeclaracionJuradaFirmadaEstado(e.getArchivoDeclaracionJuradaFirmadaEstado());

        model.setCodigoRue(e.getCodigoRue());
        model.setCodUeId(e.getCodUeId());
        model.setNombreUnidadEducativa(e.getNombreUnidadEducativa());
        model.setNombreDepartamento(e.getNombreDepartamento());
        model.setCodigoDepartamento(e.getCodigoDepartamento());
        model.setNombreDistrito(e.getNombreDistrito());
        model.setCodigoDistrito(e.getCodigoDistrito());
        model.setNombreProvincia(e.getProvincia());
        model.setNombreLocalidad(e.getLocalidad());
        model.setPais(e.getPais());

        // Agregar campos complementarios
        model.setObservacion(observaciones != null ? observaciones : List.of());
        model.setHistorialAcademico(historial != null ? historial : List.of());
        model.setEsObservado(observaciones != null && !observaciones.isEmpty());

        model.setEstadoTramite(e.getEstadoTramite());
        model.setEsRezagado(e.getEsRezagado());

        model.setGestion(e.getGestion());
        model.setNombreDepartamentoUe(e.getNombreDepartamentoUe());

        return model;
    }
}
