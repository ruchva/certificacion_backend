package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.security.filter;

import java.io.IOException;

import org.casbin.jcasbin.main.Enforcer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CasbinInterceptor implements HandlerInterceptor {

    @Autowired
    private Enforcer enforcer;

    @Autowired
    private ObjectMapper objectMapper;

    @SuppressWarnings("null")
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            sendJsonError(response, HttpServletResponse.SC_UNAUTHORIZED, "Usuario no autenticado");
            return false;
        }

        String activeRole = authentication.getAuthorities().iterator().next().getAuthority();
        String resource = request.getRequestURI();
        String action = request.getMethod();
        String domain = "backend";
        boolean allowed = enforcer.enforce(activeRole, resource, action, domain);
        if (allowed) {
            return true;
        } else {
            log.warn("Acceso denegado por CASBIN - Rol: {} Recurso: {} Acción: {}", activeRole, resource, action);
            sendJsonError(response, HttpServletResponse.SC_FORBIDDEN,
                    "Rol " + activeRole + "  " + resource + "  " + action + "  Permisos insuficientes (CASBIN)");
            return false;
        }
    }

    private void sendJsonError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        var errorResponse = new java.util.HashMap<String, Object>();
        errorResponse.put("error", message);
        errorResponse.put("status", status);
        errorResponse.put("timestamp", java.time.Instant.now().toString());

        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }

}
