package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.List;

import lombok.Data;

@Data
public class WorkerRequestDto {

    private LoteRequestInfo loteRequestInfo;
    private String jobId; // Añadido para seguimiento asíncrono
    private String username; // Añadido para notificaciones WebSocket
    private List<DiplomaGenerateDto> diplomas;

    @Data
    public static class LoteRequestInfo {
        private Long idLote;
        private Long idUnidadEducativa;
        private Long idDistrito;
        private Long idDepartamento;
        private Long codSieUe;
    }
}
