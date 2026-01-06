package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CargaDocumentoFirmadoDTO {
    @Schema(description = "Codigo Distrito")
    private int codigoDistrito;

    @Schema(description = "Gestion")
    private int gestion;

    @Schema(description = "Departamento")
    private String nombreDepartamento;
}
