package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.List;

import lombok.Data;

@Data
public class BandejaUnificadaDto {

    private BandejaInfoDto porCompletar;
    private BandejaInfoDto enviadosDDE;
    private BandejaInfoDto observados;
    private BandejaInfoDto rezagados;

    @Data
    public static class BandejaInfoDto {
        private String nombre;
        private int totalEstudiantes;
        private List<EstudianteListaDto> estudiantes;

        public BandejaInfoDto(String nombre, List<EstudianteListaDto> estudiantes) {
            this.nombre = nombre;
            this.estudiantes = estudiantes;
            this.totalEstudiantes = estudiantes != null ? estudiantes.size() : 0;
        }
    }
}
