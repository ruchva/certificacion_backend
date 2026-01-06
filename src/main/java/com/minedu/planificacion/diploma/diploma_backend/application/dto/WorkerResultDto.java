package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.List;

import lombok.Data;

@Data
public class WorkerResultDto {

    private String jobId;
    private String status; // COMPLETED, FAILED, PARTIAL
    private LoteInfo loteInfo;
    private List<DiplomaResultDto> diplomas;
    private String username; // Añadido para notificaciones WebSocket
    private String errorMessage;
    private Integer totalDocuments;
    private Integer processedDocuments;

    @Data
    public static class LoteInfo {
        private String descripcion;
        private Long idUnidadEducativa;
        private Long idDistrito;
        private String usuarioRegistro;
        private Long estado;
        private Long codSieUe;
        private Long idDepartamento;
        private Integer cantidad;
    }
}
