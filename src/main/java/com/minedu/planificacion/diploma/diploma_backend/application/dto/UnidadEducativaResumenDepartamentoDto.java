package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnidadEducativaResumenDepartamentoDto {
    private String departamento;
    private Integer idDistrito;
    private String distrito;
    private Integer unidadesEducativas;
    private Integer totalUnidadesEducativas;
    private Long totalEstudiantes;
    private Long totalRezagados;
    private Long totalValidos;
    private Long totalObservados;

    private Integer totalRegistros;

    private Long totalEstudiantesGeneral;

    private Boolean firmaDigitalEstado;
    private String firmaDigitalPath = "";
    private Long cantidadImpresion = 0L;
    private Long estado;

    private Long revisionTecnica;
    private Long notasFinales;

    private String revisionTecnicaConcat;
    private String notasFinalesConcat;

    private Boolean estadoFirmarActa = false;
}
