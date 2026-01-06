package com.minedu.planificacion.diploma.diploma_backend.shared;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public class Utils {

    /*
     * Constante que indica el año de inicio donde empieza a funcionar el sistema
     */
    private static final int GESTION_INICIO = 2025;

    private static final String[] FORMATOS_ENTRADA = new String[] {
        "yyyy-MM-dd'T'HH:mm:ss",    // 2006-12-05T00:00:00
        "yyyy-MM-dd'T'HH:mm",       // 2006-12-05T00:00
        "yyyy-MM-dd HH:mm:ss",      // 2006-12-05 23:43:21
        "yyyy-MM-dd"                // Solo fecha
    };

    private static final DateTimeFormatter FORMATO_SALIDA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /*
     * Genera una fecha en formato yyyy-MM-dd HH:mm:ss.SSSSSSSSSS
     *
     * @return String
     */
    public static String date() {
        ZoneId zone = ZoneId.of("America/La_Paz");
        ZonedDateTime now = ZonedDateTime.now(zone);

        String format = "%04d-%02d-%02d %02d:%02d:%02d.%010d";

        Integer year = now.getYear();
        Integer month = now.getMonthValue();
        Integer day = now.getDayOfMonth();
        Integer hour = now.getHour();
        Integer minute = now.getMinute();
        Integer second = now.getSecond();
        Integer nano = now.getNano();

        return String.format(format, year, month, day, hour, minute, second, nano);
    }

    public static String fechaCompleta() {
        ZoneId zone = ZoneId.of("America/La_Paz");
        ZonedDateTime now = ZonedDateTime.now(zone);

        String format = "%04d-%02d-%02d %02d:%02d:%02d.%010d";

        Integer year = now.getYear();
        Integer month = now.getMonthValue();
        Integer day = now.getDayOfMonth();
        Integer hour = now.getHour();
        Integer minute = now.getMinute();
        Integer second = now.getSecond();
        Integer nano = now.getNano();

        return String.format(format, year, month, day, hour, minute, second, nano);
    }

    public static String fecha() {
        ZoneId zone = ZoneId.of("America/La_Paz");
        ZonedDateTime now = ZonedDateTime.now(zone);

        String format = "%04d-%02d-%02d";

        Integer year = now.getYear();
        Integer month = now.getMonthValue();
        Integer day = now.getDayOfMonth();

        return String.format(format, year, month, day);
    }

    public static String hora() {
        ZoneId zone = ZoneId.of("America/La_Paz");
        ZonedDateTime now = ZonedDateTime.now(zone);

        String format = "%02d:%02d:%02d";

        Integer hour = now.getHour();
        Integer minute = now.getMinute();
        Integer second = now.getSecond();

        return String.format(format, hour, minute, second);
    }

    public static String getAnio() {
        ZoneId zone = ZoneId.of("America/La_Paz");
        ZonedDateTime now = ZonedDateTime.now(zone);

        String format = "%04d";

        Integer year = now.getYear();

        return String.format(format, year);
    }

    /*
     * Genera una ruta de archivo en formato
     * yyyy/departamento/distrito_codigoDistrito/colegio_codigoRue/codigoRude/
     *
     * @param anio
     *
     * @param nombreDepartamento
     *
     * @param codigoDistrito
     *
     * @param codigoRue
     *
     * @param codigoRude
     *
     * @param tipoArchivo
     *
     * @return String path
     */
    public static String buildArchivoPath(
            String anio,
            String nombreDepartamento,
            int codigoDistrito,
            int codigoRue,
            String nombreParalelo,
            String codigoRude,
            String tipoArchivo,
            String extension) {
        String basePath = String.format("%s/%s/%d/%d/%s/%s/",
                anio,
                nombreDepartamento,
                codigoDistrito,
                codigoRue,
                nombreParalelo,
                codigoRude);

        String path;

        switch (tipoArchivo.toLowerCase()) {
            case "declaracion_jurada":
                path = basePath + "declaracion_jurada_" + codigoRude + extension;
                break;
            case "declaracion_jurada_firmada":
                path = basePath + "declaracion_jurada_firmada_" + codigoRude + extension;
                break;
            case "diploma_firmado":
                path = basePath + "diploma_firmado_" + codigoRude + extension;
                break;
            case "diploma_plantilla":
                path = basePath + "diploma_plantilla_" + codigoRude + extension;
                break;
            case "fotografia":
                path = basePath + "fotografia_" + codigoRude + extension;
                break;
            default:
                throw new IllegalArgumentException("Tipo de archivo no soportado: " + tipoArchivo);
        }

        return path;
    }

    /**
     * Convierte null a string vacío para evitar NullPointerException
     */
    public static String nullToEmpty(String valor) {
        return Objects.toString(valor, "");
    }

    /**
     * Obtiene el nombre de la bandeja a la que se debe derivar según el rol del
     * usuario
     *
     * @param rol
     * @return
     */
    public static String getDerivarNombre(String valor) {
        switch (valor) {
            case "DIR":
                return "TL";
            case "TECSDE":
                return "JL";
            default:
                return "NO-DERIVAR";
        }
    }

    public static String formatoFecha(String fecha) {
        String[] tmp = fecha.split("-");
        return String.format("%s/%s/%s", tmp[2], tmp[1], tmp[0]);
    }

    public static String formatoFechaEstandar(String fecha) {
        String[] tmp = fecha.split("/");
        return String.format("%s-%s-%s", tmp[2], tmp[1], tmp[0]);
    }

    public static Boolean validarFecha(String fecha) {
        String regex = "^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[0-2])/\\d{4}$";
        return fecha.matches(regex);
    }

    public static List<Integer> generarRangoEnterosGestiones() {
        List<Integer> gestiones = new ArrayList<>();

        for (int anio = GESTION_INICIO; anio <= Integer.valueOf(getAnio()); anio++) {
            gestiones.add(anio);
        }

        return new ArrayList<Integer>(new HashSet<>(gestiones));
    }

        /**
     * Intenta analizar la cadena de fecha/hora con múltiples patrones conocidos 
     * y la formatea al patrón "yyyy-MM-dd".
     * * @param fechaString La cadena de fecha y hora a analizar.
     * @return La fecha formateada como "yyyy-MM-dd" o null si no se detecta ningún formato.
     */
    public static String formatearFechaAutomatica(String fechaString) {
        
        // 1. Intentar con los patrones de fecha y hora (LocalDateTime)
        for (String patron : FORMATOS_ENTRADA) {
            try {
                // Crear el formateador para el patrón actual
                DateTimeFormatter formateador = DateTimeFormatter.ofPattern(patron);
                
                // Intentar parsear como LocalDateTime
                LocalDateTime dateTime = LocalDateTime.parse(fechaString, formateador);
                
                // Si llegamos aquí, el patrón fue detectado. Formateamos y retornamos.
                System.out.println("-> Patrón detectado: " + patron);
                return dateTime.format(FORMATO_SALIDA);
                
            } catch (DateTimeParseException e) {
                // Si falla (excepción), simplemente pasamos al siguiente patrón
            }
        }
        
        // 2. Intentar como patrones de solo fecha (LocalDate) si falla LocalDateTime
        // (Esto es un buen fallback si tienes patrones de solo fecha en tu lista)
        try {
            LocalDate date = LocalDate.parse(fechaString, FORMATO_SALIDA); // Usamos el mismo patrón
            System.out.println("-> Patrón detectado: yyyy-MM-dd");
            return date.format(FORMATO_SALIDA);
        } catch (DateTimeParseException e) {

             // Falló la detección de solo fecha también
        }
        
        // 3. Si ninguno funcionó
        System.out.println("-> ERROR: No se pudo detectar un formato válido para: " + fechaString);
        return null;
    }
}
