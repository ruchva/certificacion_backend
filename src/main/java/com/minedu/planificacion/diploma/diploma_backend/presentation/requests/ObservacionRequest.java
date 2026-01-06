package com.minedu.planificacion.diploma.diploma_backend.presentation.requests;

import lombok.Data;

@Data
public class ObservacionRequest {

    private Long idObservacion;
    private String tipoObservacion; // "dip" o "sie"
    private String glosa;
    private String observacionAdicional;
    private String usuarioObservacion;
}
