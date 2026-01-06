package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.List;

import lombok.Data;

@Data
public class BandejaUnificadaPaginadaDto {

    private BandejaInfoPaginadaDto porCompletar;
    private BandejaInfoPaginadaDto enviadosDDE;
    private BandejaInfoPaginadaDto observados;
    private BandejaInfoPaginadaDto rezagados;

    @Data
    public static class BandejaInfoPaginadaDto {
        private String nombre;
        private int totalEstudiantes;
        private List<EstudianteListaDto> estudiantes;
        private String rangoIndex;
        private String totalRegistros;

        public BandejaInfoPaginadaDto(String nombre, List<EstudianteListaDto> estudiantes, String rangoIndex, String totalRegistros) {
            this.nombre = nombre;
            this.estudiantes = estudiantes;
            this.totalEstudiantes = estudiantes != null ? estudiantes.size() : 0;
            this.rangoIndex = rangoIndex;
            this.totalRegistros = totalRegistros;
        }
    }
}
