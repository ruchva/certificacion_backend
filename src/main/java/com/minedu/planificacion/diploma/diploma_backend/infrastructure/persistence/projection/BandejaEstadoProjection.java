package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection;

import java.util.List;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.BandejaEstadoEstudiantesModelDto;

public interface BandejaEstadoProjection {
    String getNombre();
    List<BandejaEstadoEstudiantesModelDto> getEstudiantes();
    String getRangoIndex();
    String getTotalRegistros();
    Integer getTotalEstudiantes();
    List<String> getHead();
}


