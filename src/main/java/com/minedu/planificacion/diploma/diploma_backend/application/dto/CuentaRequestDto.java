package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuentaRequestDto {

    private String correoElectronico;
    private String contrasenaNueva;
    private String codigoRecuperacion;
    private String codigoActivacion;
    private String codigoNuevaContrasena;

}


