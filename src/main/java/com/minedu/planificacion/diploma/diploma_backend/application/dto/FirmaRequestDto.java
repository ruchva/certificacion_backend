package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.List;

import lombok.Data;

@Data
public class FirmaRequestDto {
    // private LoteRequestInfo loteRequestInfo;
    private List<DiplomaForSignatureDto> diplomas;
    // @Data
    // public static class LoteRequestInfo {
    // private List<Long> lotes;
    // }
}
