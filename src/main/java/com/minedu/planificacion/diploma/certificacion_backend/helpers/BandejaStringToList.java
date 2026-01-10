package com.minedu.planificacion.diploma.certificacion_backend.helpers;

import java.util.List;
import java.util.stream.Collectors;

public class BandejaStringToList {
    /**
     * Convierte una lista de strings en una cadena SQL con comillas simples.
     * Ejemplo: List.of("A", "B") -> "'A','B'"
     */
    public static String toSqlList(List<String> items) {
        return items.stream().map(e -> "'" + e.replace("'", "''") + "'").collect(Collectors.joining(","));
    }
}
