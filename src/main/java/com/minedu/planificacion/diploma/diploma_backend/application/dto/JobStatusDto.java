package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobStatusDto {

    private String jobId;
    private String status;
    private String filePath;

    public enum Status {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED
    }

    // Constructor for backward compatibility
    public JobStatusDto(String jobId, String status) {
        this.jobId = jobId;
        this.status = status;
    }

}
