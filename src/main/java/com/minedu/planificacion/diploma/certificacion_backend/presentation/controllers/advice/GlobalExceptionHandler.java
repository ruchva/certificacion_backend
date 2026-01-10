package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers.advice;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import com.minedu.planificacion.diploma.certificacion_backend.domain.exceptions.TokenRefreshException;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.ResponseModel;

/**
 * Manejador global de excepciones para toda la aplicación.
 *
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Maneja excepciones de token refresh (mantiene compatibilidad).
     *
     */
    @ExceptionHandler(value = TokenRefreshException.class)
    public ResponseEntity<Object> handleTokenRefreshException(TokenRefreshException ex, WebRequest request) {
        log.warn("Token refresh error: {}", ex.getMessage());

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", new Date());
        body.put("status", HttpStatus.FORBIDDEN.value());
        body.put("error", "Forbidden");
        body.put("message", ex.getMessage());
        body.put("path", request.getDescription(false).substring(4));

        return new ResponseEntity<>(body, HttpStatus.FORBIDDEN);
    }

    /**
     * Maneja excepciones de validación de argumentos de método.
     *
     * @param ex      Excepción de validación
     * @param request Petición web
     * @return Respuesta HTTP con error usando ResponseModel
     */
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseModel<Void>> handleValidationException(MethodArgumentNotValidException ex,
            WebRequest request) {
        String mensaje = "Datos de entrada inválidos";
        String detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        log.warn("Validation error: {} - Path: {}", detalles, getRequestPath(request));

        ResponseModel<Void> response = ResponseModel.error(
                mensaje,
                HttpStatus.BAD_REQUEST.value(),
                detalles);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja excepciones de binding de datos.
     *
     * @param ex      Excepción de binding
     * @param request Petición web
     * @return Respuesta HTTP con error usando ResponseModel
     */
    @ExceptionHandler(value = BindException.class)
    public ResponseEntity<ResponseModel<Void>> handleBindException(BindException ex, WebRequest request) {
        String mensaje = "Error en el formato de los datos";
        String detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        log.warn("Bind error: {} - Path: {}", detalles, getRequestPath(request));

        ResponseModel<Void> response = ResponseModel.error(
                mensaje,
                HttpStatus.BAD_REQUEST.value(),
                detalles);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja excepciones de argumentos ilegales.
     *
     * @param ex      Excepción de argumento ilegal
     * @param request Petición web
     * @return Respuesta HTTP con error usando ResponseModel
     */
    @ExceptionHandler(value = IllegalArgumentException.class)
    public ResponseEntity<ResponseModel<Void>> handleIllegalArgumentException(IllegalArgumentException ex,
            WebRequest request) {
        log.warn("Illegal argument: {} - Path: {}", ex.getMessage(), getRequestPath(request));

        ResponseModel<Void> response = ResponseModel.error(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value());

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja excepciones de método HTTP no soportado.
     *
     * @param ex      Excepción de método no soportado
     * @param request Petición web
     * @return Respuesta HTTP con error usando ResponseModel
     */
    @ExceptionHandler(value = HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ResponseModel<Void>> handleMethodNotSupportedException(
            HttpRequestMethodNotSupportedException ex, WebRequest request) {
        String mensaje = String.format("Método '%s' no soportado para esta URL", ex.getMethod());

        log.warn("Method not supported: {} - Path: {}", mensaje, getRequestPath(request));

        ResponseModel<Void> response = ResponseModel.error(
                mensaje,
                HttpStatus.METHOD_NOT_ALLOWED.value());

        return new ResponseEntity<>(response, HttpStatus.METHOD_NOT_ALLOWED);
    }

    /**
     * Maneja excepciones de handler no encontrado (404).
     *
     * @param ex      Excepción de handler no encontrado
     * @param request Petición web
     * @return Respuesta HTTP con error usando ResponseModel
     */
    @ExceptionHandler(value = NoHandlerFoundException.class)
    public ResponseEntity<ResponseModel<Void>> handleNoHandlerFoundException(NoHandlerFoundException ex,
            WebRequest request) {
        String mensaje = "Recurso no encontrado";

        log.warn("No handler found: {} - Path: {}", ex.getRequestURL(), getRequestPath(request));

        ResponseModel<Void> response = ResponseModel.error(
                mensaje,
                HttpStatus.NOT_FOUND.value());

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    /**
     * Maneja excepciones de parámetros de petición faltantes.
     *
     * @param ex      Excepción de parámetro faltante
     * @param request Petición web
     * @return Respuesta HTTP con error usando ResponseModel
     */
    @ExceptionHandler(value = MissingServletRequestParameterException.class)
    public ResponseEntity<ResponseModel<Void>> handleMissingParameterException(
            MissingServletRequestParameterException ex, WebRequest request) {
        String mensaje = String.format("Parámetro requerido '%s' no encontrado", ex.getParameterName());

        log.warn("Missing parameter: {} - Path: {}", mensaje, getRequestPath(request));

        ResponseModel<Void> response = ResponseModel.error(
                mensaje,
                HttpStatus.BAD_REQUEST.value());

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja excepciones de tipo de argumento incorrecto.
     *
     * @param ex      Excepción de tipo incorrecto
     * @param request Petición web
     * @return Respuesta HTTP con error usando ResponseModel
     */
    @ExceptionHandler(value = MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ResponseModel<Void>> handleTypeMismatchException(MethodArgumentTypeMismatchException ex,
            WebRequest request) {
        String mensaje = String.format("Tipo de dato incorrecto para el parámetro '%s'", ex.getName());

        log.warn("Type mismatch: {} - Path: {}", mensaje, getRequestPath(request));

        ResponseModel<Void> response = ResponseModel.error(
                mensaje,
                HttpStatus.BAD_REQUEST.value());

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja excepciones de mensaje HTTP no legible.
     *
     * @param ex      Excepción de mensaje no legible
     * @param request Petición web
     * @return Respuesta HTTP con error usando ResponseModel
     */
    @ExceptionHandler(value = HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseModel<Void>> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex,
            WebRequest request) {
        String mensaje = "Formato de datos inválido en el cuerpo de la petición";

        log.warn("Message not readable: {} - Path: {}", ex.getMessage(), getRequestPath(request));

        ResponseModel<Void> response = ResponseModel.error(
                mensaje,
                HttpStatus.BAD_REQUEST.value());

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja excepciones generales no capturadas de cualquier capa.
     *
     * @param ex      Excepción general
     * @param request Petición web
     * @return Respuesta HTTP con error usando ResponseModel
     */
    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<ResponseModel<Void>> handleGenericException(Exception ex, WebRequest request) {
        HttpStatus status = determineHttpStatus(ex);
        String mensaje = determineErrorMessage(ex);
        String detalle = determineErrorDetail(ex);

        log.error("Exception caught: {} - Type: {} - Path: {}",
                ex.getMessage(), ex.getClass().getSimpleName(), getRequestPath(request), ex);

        ResponseModel<Void> response = ResponseModel.error(
                mensaje,
                status.value(),
                detalle);

        return new ResponseEntity<>(response, status);
    }

    /**
     * Determina el código HTTP apropiado basado en el tipo de excepción.
     *
     * @param ex Excepción a analizar
     * @return Código HTTP correspondiente
     */
    private HttpStatus determineHttpStatus(Exception ex) {
        // Excepciones de validación
        if (ex instanceof IllegalArgumentException) {
            return HttpStatus.BAD_REQUEST;
        }

        // Excepciones de datos no encontrados
        if (ex instanceof RuntimeException) {
            String message = ex.getMessage() != null ? ex.getMessage().toLowerCase() : "";
            if (message.contains("not found") || message.contains("no encontrado") ||
                    message.contains("does not exist") || message.contains("no existe")) {
                return HttpStatus.NOT_FOUND;
            }
            if (message.contains("access denied") || message.contains("acceso denegado") ||
                    message.contains("forbidden") || message.contains("prohibido")) {
                return HttpStatus.FORBIDDEN;
            }
            if (message.contains("invalid") || message.contains("inválido") ||
                    message.contains("bad request") || message.contains("solicitud incorrecta")) {
                return HttpStatus.BAD_REQUEST;
            }
        }

        // Excepciones de base de datos
        if (ex.getClass().getName().contains("DataAccess") ||
                ex.getClass().getName().contains("SQL") ||
                ex.getClass().getName().contains("JPA")) {
            return HttpStatus.UNPROCESSABLE_ENTITY;
        }

        // Excepciones de red/conexión
        if (ex.getClass().getName().contains("Connect") ||
                ex.getClass().getName().contains("Timeout") ||
                ex.getClass().getName().contains("Network")) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }

        // Por defecto, error interno del servidor
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    /**
     * Determina el mensaje de error apropiado para mostrar al usuario.
     *
     * @param ex Excepción a analizar
     * @return Mensaje de error amigable
     */
    private String determineErrorMessage(Exception ex) {
        // Si es una excepción de validación, usar el mensaje original
        if (ex instanceof IllegalArgumentException) {
            return ex.getMessage();
        }

        // Si es RuntimeException con mensaje descriptivo, usarlo
        if (ex instanceof RuntimeException && ex.getMessage() != null && !ex.getMessage().isEmpty()) {
            String message = ex.getMessage();
            // Si el mensaje parece técnico, devolver uno más amigable
            if (message.contains("Exception") || message.contains("Error") ||
                    message.contains("Failed") || message.contains("Unable")) {
                return "Error en el procesamiento de la solicitud";
            }
            return message;
        }

        // Mensaje genérico para errores técnicos
        return "Error interno del servidor";
    }

    /**
     * Determina los detalles técnicos del error para logging.
     *
     * @param ex Excepción a analizar
     * @return Detalles técnicos del error
     */
    private String determineErrorDetail(Exception ex) {
        // Para errores de validación, no mostrar detalles técnicos
        if (ex instanceof IllegalArgumentException) {
            return null;
        }

        // Para otros errores, incluir información técnica básica
        return String.format("Tipo: %s, Mensaje: %s",
                ex.getClass().getSimpleName(),
                ex.getMessage() != null ? ex.getMessage() : "Sin mensaje");
    }

    /**
     * Obtiene la ruta de la petición de forma segura.
     *
     * @param request Petición web
     * @return Ruta de la petición
     */
    private String getRequestPath(WebRequest request) {
        try {
            return request.getDescription(false).substring(4);
        } catch (Exception e) {
            return "unknown";
        }
    }
}
