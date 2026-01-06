package com.minedu.planificacion.diploma.diploma_backend.domain.exceptions;

/**
 * Excepción específica para errores al consultar observaciones.
 */
public class QueryException extends RuntimeException {

    public QueryException(String message, Throwable cause) {
        super(message, cause);
    }
}


