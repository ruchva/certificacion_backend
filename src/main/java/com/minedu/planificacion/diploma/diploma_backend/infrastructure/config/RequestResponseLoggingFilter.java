package com.minedu.planificacion.diploma.diploma_backend.infrastructure.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro para el logging de requests y responses HTTP.
 *
 */
@Component
@Order(1)
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestResponseLoggingFilter.class);
    private final ObjectMapper objectMapper;

    /**
     * Constructor que inyecta ObjectMapper para serialización JSON.
     *
     * @param objectMapper Mapper para conversión de objetos a JSON
     */
    public RequestResponseLoggingFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * {@inheritDoc}
     *
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                  @NonNull HttpServletResponse response,
                                  @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        log.debug("Procesando petición HTTP: {} {}", request.getMethod(), request.getRequestURI());

        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);
        long startTime = System.currentTimeMillis();

        try {
            filterChain.doFilter(requestWrapper, responseWrapper);
        } finally {
            long timeTaken = System.currentTimeMillis() - startTime;

            try {
                logRequestDetails(request);
                logResponseDetails(response, responseWrapper, timeTaken);
            } catch (Exception e) {
                log.error("Error al registrar información de request/response: {}", e.getMessage(), e);
            } finally {
                responseWrapper.copyBodyToResponse();
            }
        }
    }

    /**
     * Registra los detalles de la petición HTTP.
     *
     * @param request Petición HTTP a registrar
     */
    private void logRequestDetails(HttpServletRequest request) {
        String requestDetails = String.format("REQUEST: %s %s",
            request.getMethod(), request.getRequestURI());
        log.info(requestDetails);
    }

    /**
     * Registra los detalles de la respuesta HTTP.
     *
     * @param response Respuesta HTTP
     * @param responseWrapper Wrapper de la respuesta con contenido cacheado
     * @param timeTaken Tiempo de procesamiento en milisegundos
     */
    private void logResponseDetails(HttpServletResponse response,
                                  ContentCachingResponseWrapper responseWrapper,
                                  long timeTaken) {

        String responseBody = new String(responseWrapper.getContentAsByteArray(), StandardCharsets.UTF_8);
        String formattedBody = formatearRespuestaJSON(responseBody);

        if (!formattedBody.isEmpty()) {
            log.info("RESPONSE: status={}, time={}ms\n{}",
                response.getStatus(), timeTaken, formattedBody);
        } else {
            log.info("RESPONSE: status={}, time={}ms",
                response.getStatus(), timeTaken);
        }
    }

    /**
     * Formatea la respuesta como JSON si es posible, manteniendo el formato original si no.
     *
     * @param responseBody Cuerpo de la respuesta como string
     * @return Respuesta formateada o original si no es JSON válido
     */
    private String formatearRespuestaJSON(String responseBody) {
        if (responseBody.isEmpty()) {
            return responseBody;
        }

        try {
            Object json = objectMapper.readValue(responseBody, Object.class);
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
        } catch (Exception e) {
            log.trace("La respuesta no es un JSON válido, se registrará como texto plano: {}", e.getMessage());
            return responseBody;
        }
    }
}
