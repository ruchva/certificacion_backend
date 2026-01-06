package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ObservacionDto {
    private int id;
    private String tipo;
    private String glosa;
    private String fechaRegistro = "";
    private boolean estado;
}
