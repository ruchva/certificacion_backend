package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.mappers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EstudiantesAliasMapper {
    private static final Map<String, String> alias = new HashMap<>();

    static {
        alias.put("codigo_rude", "codigo_rude");
        alias.put("ci", "cedula");
        alias.put("nombre", "nombre");
        alias.put("apellido_paterno", "ap_paterno");
        alias.put("apellido_materno", "ap_materno");
    }

    public static String getValue(String key) {
        return alias.getOrDefault(key, "nombre");
    }

    public static List<String> getKeys() {
        return new ArrayList<>(alias.keySet());
    }
}
