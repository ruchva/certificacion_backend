package com.minedu.planificacion.diploma.certificacion_backend.helpers;

public class BandejaStringOrden {
    public static String revisar(String texto) {
        return texto.matches("^(.+):(asc|des)$") ? texto : "nombre:asc";
    }

    public static String[] separarOrden(String texto) {
        return texto.split(":");
    }
}
