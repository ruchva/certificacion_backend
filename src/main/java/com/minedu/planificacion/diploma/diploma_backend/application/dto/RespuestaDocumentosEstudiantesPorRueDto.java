package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.Data;

@Data
public class RespuestaDocumentosEstudiantesPorRueDto {
    private String statusCode;
    private String statusMessage;
    private String data;
    private String error;
}
