package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RezagadosCambioEstadoModel {
    private String codigoRude;
    private String estado;
    private LocalDateTime fechaModificacion;
    private Boolean esRezagado;
}
