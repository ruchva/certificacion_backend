package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RezagadosDerivadoModel {
    private String codigoRude;
    private String estado;
    private Date fechaModificacion;
    private Boolean esRezagado;
}
