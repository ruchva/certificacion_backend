package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.util.List;

import org.springframework.stereotype.Component;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.HistorialAcademicoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObservacionDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.InformacionEstudianteProjection;

@Component
public class InformacionEstudianteMapper {

    /**
     * Mapea una proyección de estudiante a su DTO completo.
     *
     * @param projection    Proyección obtenida del repositorio
     * @param observaciones Lista de observaciones del estudiante
     * @param historial     Lista de registros del historial académico
     * @return DTO completo con toda la información del estudiante
     */
    public InformacionEstudianteDto toDto(InformacionEstudianteProjection projection, List<ObservacionDto> observaciones, List<HistorialAcademicoDto> historial) {
        if (projection == null)
            return null;

        InformacionEstudianteDto dto = new InformacionEstudianteDto();
        dto.setCodigoRude(projection.getCodigoRude());
        dto.setApPaterno(projection.getApPaterno());
        dto.setApMaterno(projection.getApMaterno());
        dto.setNombre(projection.getNombre());
        dto.setFechaNacimiento(projection.getFechaNacimiento());
        dto.setGenero(projection.getGenero());
        dto.setCedula(projection.getCedula());
        dto.setCedulaComplemento(projection.getCedulaComplemento());
        dto.setDni(projection.getDni());
        dto.setParalelo(projection.getParalelo());
        dto.setEstadoMatricula(projection.getEstadoMatricula());

        dto.setArchivoFotoDigital(projection.getArchivoFotoDigital());
        dto.setArchivoFotoDigitalEstado(projection.getArchivoFotoDigitalEstado());
        dto.setArchivoDeclaracionJurada(projection.getArchivoDeclaracionJurada());
        dto.setArchivoDeclaracionJuradaEstado(projection.getArchivoDeclaracionJuradaEstado());
        dto.setArchivoDeclaracionJuradaFirmada(projection.getArchivoDeclaracionJuradaFirmada());
        dto.setArchivoDeclaracionJuradaFirmadaEstado(projection.getArchivoDeclaracionJuradaFirmadaEstado());

        dto.setCodigoRue(projection.getCodigoRue());
        dto.setNombreUnidadEducativa(projection.getNombreUnidadEducativa());
        dto.setNombreDepartamento(projection.getNombreDepartamento());
        dto.setCodigoDepartamento(projection.getCodigoDepartamento());
        dto.setNombreDistrito(projection.getNombreDistrito());
        dto.setCodigoDistrito(projection.getCodigoDistrito());
        dto.setNombreProvincia(projection.getNombreProvincia());
        dto.setNombreLocalidad(projection.getNombreLocalidad());
        dto.setPais(projection.getPais());

        // Agregar campos complementarios
        dto.setObservacion(observaciones != null ? observaciones : List.of());
        dto.setHistorialAcademico(historial != null ? historial : List.of());
        dto.setEsObservado(observaciones != null && !observaciones.isEmpty());

        return dto;
    }

    public List<InformacionEstudianteDto> toDto(List<InformacionEstudianteProjection> projections) {

        if (projections == null || projections.isEmpty()) {
            return List.of();
        }

        return projections.stream()
                .map(p -> toDto(p, null, null))
                .toList();
    }

}
