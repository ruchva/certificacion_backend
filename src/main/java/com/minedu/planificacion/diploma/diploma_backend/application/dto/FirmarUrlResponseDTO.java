package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FirmarUrlResponseDTO {

    @JsonProperty("job_id")
    private String jobId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("message")
    private String message;

    @JsonProperty("signed_pdf_url")
    private String signedPdfUrl;

    @JsonProperty("callback_url")
    private String callbackUrl;
}


