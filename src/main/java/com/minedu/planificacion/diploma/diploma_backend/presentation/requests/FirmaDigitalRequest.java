package com.minedu.planificacion.diploma.diploma_backend.presentation.requests;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FirmaDigitalRequest {
    private String codigoPin;
    private String urlDocumento;
}
