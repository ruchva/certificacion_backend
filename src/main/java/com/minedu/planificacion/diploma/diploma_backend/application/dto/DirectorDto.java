package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.Data;

@Data
public class DirectorDto implements DirectorProjection {
    private Long id;
    private String correo;
}
