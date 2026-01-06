package com.minedu.planificacion.diploma.diploma_backend.application.dto;

public class SincronizarTramitesEstudiantesDto {
    private String tramites;
    private String estudiantes;

    public String getTramites() {
        return tramites;
    }

    public void setTramites(String tramites) {
        this.tramites = tramites;
    }

    public String getEstudiantes() {
        return estudiantes;
    }

    public void setEstudiantes(String estudiantes) {
        this.estudiantes = estudiantes;
    }
}
