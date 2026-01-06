package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResponseDocumentsModel {
    private Integer statusCode;
    private String statusMessage;
    private UrlModel data;
    private String error;
}
