package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.List;

import lombok.Data;

@Data
public class FirmaResultDto {
    // private LoteInfo loteInfo;
    private String jobId;
    private String status; // COMPLETED, FAILED, PARTIAL
    private List<DiplomaSignedDto> diplomas;
    private String errorMessage;
    private String usuarioFirma;
    private Integer cantidadFirmados;
    // @Data
    // public static class LoteInfo {
    // private String descripcion;
    // private Long idLote;
    // private String usuarioFirma;
    // private Integer cantidad;
    // }
}
