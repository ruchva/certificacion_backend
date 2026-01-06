package com.minedu.planificacion.diploma.diploma_backend.domain.enums;

public enum TipoImagenEnum {
    DECLARACION_JURADA("DECLARACION_JURADA"),
    FOTOGRAFIA("FOTOGRAFIA"),
    DECLARACION_JURADA_FIRMADA("DECLARACION_JURADA_FIRMADA");

    private final String valor;

    TipoImagenEnum(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    public static TipoImagenEnum fromString(String tipo) {
        if (tipo == null)
            return null;

        String tipoNorm = tipo.trim().toUpperCase();
        if ("DECLARACION_JURADA".equals(tipoNorm))
            return DECLARACION_JURADA;
        if ("FOTOGRAFIA".equals(tipoNorm))
            return FOTOGRAFIA;
        if ("DECLARACION_JURADA_FIRMADA".equals(tipoNorm))
            return DECLARACION_JURADA_FIRMADA;

        return null;
    }
}
