package com.minedu.planificacion.diploma.diploma_backend.presentation.responses;

import java.util.List;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionEstudianteDto;

import lombok.Data;

@Data
public class UnidadesEducativasResponse {
    private List<InformacionEstudianteDto> listaEstudiantes;
    private String totalRegistros;
    private String rangoIndex;
}
