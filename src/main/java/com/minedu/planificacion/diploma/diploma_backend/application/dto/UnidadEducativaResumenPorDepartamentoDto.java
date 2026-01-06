package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnidadEducativaResumenPorDepartamentoDto {
    private String departamento;
    private Integer idDistrito;
    private String distrito;
    private Integer unidadesEducativas;
    private Integer totalUnidadesEducativas;
    private Long totalEstudiantes;
    private Long totalRezagados;
    private Long totalValidos;
    private Long totalObservados;
    @JsonIgnore
    private Integer totalRegistros;
    @JsonIgnore
    private Long totalEstudiantesGeneral;

    private boolean firmaDigitalEstado;
    private String firmaDigitalPath = "";
    private Long cantidadImpresion = 0L;
    private Long estado;
}
