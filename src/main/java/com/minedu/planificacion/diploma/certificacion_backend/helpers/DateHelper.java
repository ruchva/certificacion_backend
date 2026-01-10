package com.minedu.planificacion.diploma.certificacion_backend.helpers;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DateHelper {
    /**
     * Convierte un objeto (que viene de la BD) a LocalDate de forma segura.
     */
    public static LocalDate toLocalDate(Object obj) {
        if (obj == null)
            return null;

        if (obj instanceof java.sql.Date)
            return ((java.sql.Date) obj).toLocalDate();

        return null;
    }

    /**
     * Convierte un objeto (que viene de la BD) a LocalDateTime de forma segura.
     */
    public static LocalDateTime toLocalDateTime(Object obj) {
        if (obj == null)
            return null;

        if (obj instanceof java.sql.Timestamp)
            return ((java.sql.Timestamp) obj).toLocalDateTime();

        return (LocalDateTime) obj;
    }
}
