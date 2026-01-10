package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.impl.RedisJobQueueImpl;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/queue")
/*
 * Controlador para verificar el estado de la cola de trabajos Redis
 * TODO: Refactorizar este controlador
 */
public class RedisHealthController {

    private final RedisJobQueueImpl redisJobQueue;

    /*
     * Endpoint para verificar el estado de la cola de trabajos Redis
     *
     * @return ResponseEntity<Map<String, Object>>
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getQueueHealth() {
        try {
            if (redisJobQueue == null) {
                Map<String, Object> health = Map.of(
                        "status", "DISABLED",
                        "queue", "DISABLED",
                        "message", "Cola de trabajos Redis no está configurada",
                        "timestamp", System.currentTimeMillis());
                return ResponseEntity.ok(health);
            }

            boolean isConnected = redisJobQueue.isRedisConnected();
            Map<String, Object> health = Map.of(
                    "status", isConnected ? "UP" : "DOWN",
                    "queue", isConnected ? "CONNECTED" : "DISCONNECTED",
                    "timestamp", System.currentTimeMillis());

            return ResponseEntity.ok(health);
        } catch (Exception e) {
            Map<String, Object> error = Map.of(
                    "status", "ERROR",
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis());
            return ResponseEntity.status(500).body(error);
        }
    }

    /*
     * Endpoint para obtener las estadísticas de la cola de trabajos Redis
     *
     * @return ResponseEntity<Map<String, Object>>
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getQueueStats() {
        try {
            if (redisJobQueue == null) {
                Map<String, Object> stats = Map.of(
                        "directory", "N/A",
                        "totalJobs", 0L,
                        "isConnected", false,
                        "message", "Cola de trabajos Redis no está configurada");
                return ResponseEntity.ok(stats);
            }

            Map<String, Object> stats = redisJobQueue.getStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = Map.of(
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis());
            return ResponseEntity.status(500).body(error);
        }
    }

    /*
     * Endpoint para obtener los últimos trabajos de la cola de trabajos Redis
     *
     * @return ResponseEntity<Map<String, Object>>
     */
    @GetMapping("/jobs")
    public ResponseEntity<Map<String, Object>> getLastJobs(
            @RequestParam(defaultValue = "10") int count) {
        try {
            if (redisJobQueue == null) {
                Map<String, Object> response = Map.of(
                        "message", "Cola de trabajos Redis no está configurada",
                        "timestamp", System.currentTimeMillis());
                return ResponseEntity.ok(response);
            }

            Map<String, Object> jobs = redisJobQueue.getLastJobs(count);
            return ResponseEntity.ok(jobs);
        } catch (Exception e) {
            Map<String, Object> error = Map.of(
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis());
            return ResponseEntity.status(500).body(error);
        }
    }
}
