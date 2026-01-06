package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FirmarUrlRequestDTO {

    @JsonProperty("job_id")
    private String jobId;

    @JsonProperty("url_archivo")
    private String urlArchivo;

    @JsonProperty("nombre_archivo")
    private String nombreArchivo;

    @JsonProperty("callback_url")
    private String callbackUrl;

    @JsonProperty("pin")
    private String pin;

    @JsonProperty("path_archivo")
    private String pathArchivo;
}
