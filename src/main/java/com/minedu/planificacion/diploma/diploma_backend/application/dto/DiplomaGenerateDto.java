package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiplomaGenerateDto {

    private String serie;//next_serie_secuencias
    private String departamento;
    private Long distrito;
    private Long codigoRue;
    private String paralelo;
    private String codigoRude;
    private String especialidad;
    private String nombreCompleto;
    private String lugarNacimiento;
    private String fechaNacimiento;//Ej. 12 de Mayo de 1994
    private String ciudadEmision;
    private String diaEmision;
    private String mesAnioEmision;
    //private String codigoBarras1;//QR
    private String codigoBarras2;//Barras - serie
    private String firma1;
    private String cargo1;
    private Long idTramite;
    private String fotoPath;
    private Long idLote; // ID del lote de impresión al que pertenece este diploma
}
