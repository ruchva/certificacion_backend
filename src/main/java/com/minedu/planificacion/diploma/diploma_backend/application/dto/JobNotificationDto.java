package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobNotificationDto {

    private String jobId;
    private String status; // "COMPLETED" o "FAILED"
    private String message; // Mensaje opcional, ej. "Procesados 9980 de 10000 con 20 errores."
    private String resultsUrl; // URL opcional al bucket con los resultados

}
