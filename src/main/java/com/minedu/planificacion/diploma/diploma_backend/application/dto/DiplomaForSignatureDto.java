package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiplomaForSignatureDto {
    private String diplomaGenerado;
    private Long idLote;
    private String codigoRude;
}
