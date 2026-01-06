package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CargaDocumentoRevisionDTO {

    @Schema(description = "Código RUE de la unidad educativa")
    private Integer codigoRue;

    @Schema(description = "Paralelo")
    private String paralelo;
}
