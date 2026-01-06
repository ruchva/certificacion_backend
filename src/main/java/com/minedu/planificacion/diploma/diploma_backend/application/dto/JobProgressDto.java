package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobProgressDto {
    private String jobId;
    private String status; // "IN_PROGRESS", "COMPLETED", "FAILED"
    private int progress; // 0-100
    private String message;
    private String fileUrl; // URL del archivo ZIP al completar
}
