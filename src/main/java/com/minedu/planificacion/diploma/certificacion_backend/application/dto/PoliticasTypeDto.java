package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticasTypeDto {

    private String sujeto;// rol
    private String objeto;// url
    private String accion;
    private String app;// frontend o backend

}
