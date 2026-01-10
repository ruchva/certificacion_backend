package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthCheckController {

    @Value("${spring.application.name}")
    private String appName;

    @Value("${info.app.version}")
    private String appVersion;

    @GetMapping("/estado")
    public Map<String, String> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "ok");
        response.put("appName", appName);
        response.put("appVersion", appVersion);
        return response;
    }
}
