package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InformacionDistritoModel {
    private String nombreDistrito;
    private String nombreDepartamento;
    private String sigla;
}
