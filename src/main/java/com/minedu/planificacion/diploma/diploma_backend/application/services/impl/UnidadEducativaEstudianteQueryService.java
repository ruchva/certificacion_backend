package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.HistorialAcademicoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.InformacionEstudianteMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.InformacionEstudianteProjection;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.HistorialAcademicoRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UnidadesEducativasRepository;

import lombok.RequiredArgsConstructor;

/**
 * Servicio especializado en obtener información de estudiantes de una unidad educativa.
 * Permite reutilizar la misma lógica de armado de DTO en distintos servicios.
 */
@Service
@RequiredArgsConstructor
public class UnidadEducativaEstudianteQueryService {

    private final UnidadesEducativasRepository unidadesEducativasRepository;
    private final InformacionEstudianteMapper informacionEstudianteMapper;
    private final HistorialAcademicoRepository historialAcademicoRepository;

    public UnidadEducativaEstudianteDto obtenerEstudiantesPorCodigoRue(int codigoRue) {
        List<InformacionEstudianteProjection> estudiantes = unidadesEducativasRepository.obtenerEstudiantes(codigoRue);
        List<InformacionEstudianteDto> estudiantesDto = informacionEstudianteMapper.toDto(estudiantes);

        if (estudiantes.isEmpty()) {
            UnidadEducativaEstudianteDto dto = new UnidadEducativaEstudianteDto();
            dto.setEstudiantes(estudiantesDto);
            return dto;
        }

        List<String> rudes = estudiantes.stream()
                .map(InformacionEstudianteProjection::getCodigoRude)
                .toList();

        List<HistorialAcademicoDto> historiales = historialAcademicoRepository.findHistorialAcademicoByRudeIn(rudes);

        Map<String, List<HistorialAcademicoDto>> mapaHistoriales = historiales.stream()
                .collect(Collectors.groupingBy(HistorialAcademicoDto::getCodigoRude));

        estudiantesDto.forEach(estudiante -> estudiante
                .setHistorialAcademico(mapaHistoriales.getOrDefault(estudiante.getCodigoRude(), List.of())));

        InformacionEstudianteProjection primerEstudiante = estudiantes.get(0);

        UnidadEducativaEstudianteDto dto = new UnidadEducativaEstudianteDto();
        dto.setDepartamento(primerEstudiante.getNombreDepartamento());
        dto.setIdDistrito(primerEstudiante.getCodigoDistrito());
        dto.setCodigoRue(primerEstudiante.getCodigoRue());
        dto.setEstudiantes(estudiantesDto);
        return dto;
    }
}
