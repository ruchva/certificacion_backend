package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class DerivadoEstadoModel {
    private List<String> observados = new ArrayList<>();
    private List<String> rezagados = new ArrayList<>();
    private List<String> derivados = new ArrayList<>();
}
