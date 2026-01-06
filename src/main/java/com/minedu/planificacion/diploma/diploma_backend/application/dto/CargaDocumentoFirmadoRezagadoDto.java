package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CargaDocumentoFirmadoRezagadoDto {
    @Schema(description = "Codigo Rude")
    private String codigoRude;

    @Schema(description = "Gestion")
    private int gestion;

    @Schema(description = "Departamento")
    private String nombreDepartamento;
}
