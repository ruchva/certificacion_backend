package com.minedu.planificacion.diploma.diploma_backend.domain.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Tipos de archivos permitidos para cargar documentos")
public enum TipoCargaArchivosEnum {

    // DBD_RV_003_DECLARACION_JURADA_REVISION_TRAMITES"
    @Schema(description = "DBD_RV_003")
    DBD_RV_003("DBD_RV_003"),

    @Schema(description = "ACTA_FIRMADA")
    ACTA_FIRMADA("ACTA_FIRMADA");

    private final String valor;

    TipoCargaArchivosEnum(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    /**
     * Convierte un string en un valor.
     */
    public static TipoCargaArchivosEnum fromString(String tipo) {
        if (tipo == null)
            return null;

        String tipoNorm = tipo.trim().toUpperCase();

        for (TipoCargaArchivosEnum v : values()) {
            if (v.name().equalsIgnoreCase(tipoNorm) || v.valor.equalsIgnoreCase(tipoNorm)) {
                return v;
            }
        }
        return null;
    }
}
