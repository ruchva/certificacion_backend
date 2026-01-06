package com.minedu.planificacion.diploma.diploma_backend.domain.models;

public class PeriodoUpdateModel {
    private String inicio;
    private String fin;

    public String getInicio() {
        return inicio;
    }
    public void setInicio(String inicio) {
        this.inicio = inicio;
    }
    public String getFin() {
        return fin;
    }
    public void setFin(String fin) {
        this.fin = fin;
    }
}
