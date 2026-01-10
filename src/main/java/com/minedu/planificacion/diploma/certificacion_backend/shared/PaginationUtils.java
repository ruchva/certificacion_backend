package com.minedu.planificacion.diploma.certificacion_backend.shared;

/**
 * Utilidad para manejar paginación de listas
 */
public final class PaginationUtils {

    /**
     * Calcula el inicio para la consulta SQL
     *
     * @param pagina Número de página (base 1)
     * @param limite Límite de registros
     * @return Inicio calculado
     */
    public static int calcularInicio(int pagina, int limite) {
        return (pagina - 1) * limite;
    }

    /**
     * Construye el rango de índice de páginas
     *
     * @param elementosEnPagina Número de elementos por página
     * @param totalRegistros    Total de registros disponibles
     * @return Rango de índice en formato "1-n"
     */
    public static String construirRangoIndex(int elementosEnPagina, long totalRegistros) {
        if (totalRegistros == 0 || elementosEnPagina == 0) {
            return "0-0";
        }
        int totalPaginas = (int) Math.ceil((double) totalRegistros / elementosEnPagina);
        return String.format("1-%d", totalPaginas);
    }
}
