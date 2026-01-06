package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudFirmaUrlDTO {
    private String uuid_track;
    private String url_archivo;
    private String nombre_archivo;
    private Integer usuario_id;
    private String pin;
}

