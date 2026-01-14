package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.security.filter;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.security.TokenJwtConfig;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class StaticTokenFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(StaticTokenFilter.class);

    @SuppressWarnings("removal")
    private final AntPathRequestMatcher workerPathMatcher = new AntPathRequestMatcher("/api/worker/**");
    private final String expectedToken;

    public StaticTokenFilter(String expectedToken) {
        // Guardamos solo el token, sin el prefijo "Bearer ".
        this.expectedToken = expectedToken;
    }

    @SuppressWarnings("null")
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Este filtro SOLO debe actuar sobre las rutas del worker.
        if (!workerPathMatcher.matches(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authorizationHeader = request.getHeader(TokenJwtConfig.HEADER_AUTHORIZATION);
        log.info("Petición a ruta de worker [{}]. Cabecera 'Authorization' recibida: '{}'",
                request.getRequestURI(), authorizationHeader);

        boolean isValid = false;

        if (authorizationHeader != null) {
            // Extraemos el token, eliminando el prefijo "Bearer " si existe.
            String token = authorizationHeader.startsWith(TokenJwtConfig.PREFIX_TOKEN)
                    ? authorizationHeader.substring(TokenJwtConfig.PREFIX_TOKEN.length())
                    : authorizationHeader; // Quitamos el prefijo

            // Comparamos el token recibido (limpiando espacios) con el esperado.
            isValid = expectedToken.equals(token.trim());
        }

        if (!isValid) {
            log.warn("Acceso DENEGADO a ruta de worker. Token inválido o ausente. Se esperaba '{}'.", expectedToken);
            Map<String, String> body = new HashMap<>();
            body.put("error", "Token de worker inválido o ausente.");
            body.put("message", "Acceso no autorizado.");
            response.getWriter().write(new ObjectMapper().writeValueAsString(body));
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(TokenJwtConfig.CONTENT_TYPE);
            return; // Detenemos la cadena de filtros
        }

        // Si el token es válido, continuamos con la cadena de filtros.
        log.info("Acceso PERMITIDO a ruta de worker. Token estático validado correctamente.");
        // Establecemos una autenticación simple con un rol específico para el worker.
        var auth = new UsernamePasswordAuthenticationToken(
                "worker-service",
                null,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_WORKER")));
        SecurityContextHolder.getContext().setAuthentication(auth);

        filterChain.doFilter(request, response);
    }
}
