package com.minedu.planificacion.diploma.diploma_backend.application.dto;

public class SincronizarEstudiantesTramitesDto {
    private String estudiantes;
    private String tramites;

    public String getEstudiantes() {
        return estudiantes;
    }

    public void setEstudiantes(String estudiantes) {
        this.estudiantes = estudiantes;
    }

    public String getTramites() {
        return tramites;
    }

    public void setTramites(String tramites) {
        this.tramites = tramites;
    }
}
