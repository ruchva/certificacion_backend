package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import java.util.List;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionEstudianteDto;

import lombok.Data;

@Data
public class BandejaEstadoModel {
    private String nombre;
    private List<InformacionEstudianteModel> estudiantes;
    private String rangoIndex;
    private Integer totalRegistros;
    private Integer totalEstudiantes;
    private List<String> head;
}
