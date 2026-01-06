package com.minedu.planificacion.diploma.diploma_backend.presentation.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EstudiantesImagenDigitalResponse {
    private String archivoFoto;
    private String archivoDeclaracion;
    private String archivoDeclaracionFirmada;
    private String mensaje;
}
