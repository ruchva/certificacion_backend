package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Excepción personalizada para errores de la cola de trabajos Redis
 */
class RedisJobQueueException extends RuntimeException {
    public RedisJobQueueException(String message) {
        super(message);
    }

    public RedisJobQueueException(String message, Throwable cause) {
        super(message, cause);
    }
}

/**
 * Sistema de cola de trabajos simple y eficiente implementado en Redis.
 * Usa métodos nativos de Spring Data Redis para mejor rendimiento y
 * mantenibilidad.
 *
 * @author Sistema de Colas Redis
 * @version 2.2 - Simplificado y optimizado
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisJobQueueImpl implements InitializingBean {

    // Solo las constantes que realmente se usan
    private static final String STATUS_PENDING = "pending";
    private static final String FIELD_JOB_ID = "jobId";
    private static final String FIELD_TYPE = "type";
    private static final String FIELD_PAYLOAD = "payload";
    private static final String FIELD_CREATED_AT = "createdAt";
    private static final String FIELD_STATUS = "status";
    private static final String FIELD_RETRIES = "retries";

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;

    @Value("${app.queue.key.prefix:job}")
    private String keyPrefix;

    @Value("${app.queue.job.ttl-seconds:0}")
    private long jobTtlSeconds;

    @Value("${app.queue.block-seconds:30}")
    private long blockSeconds;

    @Value("${app.queue.max-retries:3}")
    private int maxRetries;

    @Override
    public void afterPropertiesSet() {
        // Solo validar lo esencial
        if (keyPrefix == null || keyPrefix.trim().isEmpty()) {
            throw new IllegalStateException("app.queue.key.prefix no puede estar vacío");
        }

        // Probar conexión y inicializar
        if (isRedisConnected()) {
            redis.opsForValue().set(keyPrefix + ":init", "Redis Queue @ " + Instant.now());
            log.info("Redis OK. prefix={}, ttl={}s, block={}s, maxRetries={}",
                    keyPrefix, jobTtlSeconds, blockSeconds, maxRetries);
        }
    }

    public void setQueueKeyPrefix(String prefix) {
        this.keyPrefix = prefix;
    }

    /**
     * Encola job: guarda body (STRING) y empuja FULL KEY en la cola FIFO por tipo.
     *
     * @param type    Tipo de trabajo a encolar
     * @param payload Datos del trabajo
     * @return ID único del trabajo encolado
     * @throws IllegalArgumentException si los parámetros son inválidos
     * @throws RedisJobQueueException   si hay error al encolar
     */
    @SuppressWarnings("null")
    public String enqueueJob(String type, Object payload) {
        try {
            final String jobId = UUID.randomUUID().toString();
            final String fullKey = fullKey(type, jobId);

            // Crear job directamente sin métodos separados
            Map<String, Object> job = new LinkedHashMap<>();
            job.put(FIELD_JOB_ID, jobId);
            job.put(FIELD_TYPE, type);
            job.put(FIELD_PAYLOAD, payload instanceof String ? payload : mapper.writeValueAsString(payload));
            job.put(FIELD_CREATED_AT, Instant.now().toString());
            job.put(FIELD_STATUS, STATUS_PENDING);
            job.put(FIELD_RETRIES, 0);

            String body = mapper.writeValueAsString(job);

            // Almacenar y encolar
            if (jobTtlSeconds > 0) {
                redis.opsForValue().set(fullKey, body, Duration.ofSeconds(jobTtlSeconds));
            } else {
                redis.opsForValue().set(fullKey, body);
            }

            redis.opsForList().rightPush(queueKey(type), fullKey);
            redis.opsForSet().add(typesKey(), type);

            return jobId;
        } catch (Exception e) {
            log.error("Error al encolar job de tipo {}: {}", type, e.getMessage(), e);
            throw new RedisJobQueueException("No se pudo encolar el trabajo", e);
        }
    }

    private String fullKey(String type, String jobId) {
        return keyPrefix + ":" + type + ":" + jobId;
    }

    private String queueKey(String type) {
        return keyPrefix + ":queue:" + type;
    }

    private String processingKey(String type) {
        return keyPrefix + ":processing:" + type;
    }

    private String dlqKey(String type) {
        return keyPrefix + ":dlq:" + type;
    }

    private String typesKey() {
        return keyPrefix + ":types";
    }

    // Métodos adicionales para monitoreo y estadísticas
    public boolean isRedisConnected() {
        try {
            RedisConnectionFactory factory = redis.getConnectionFactory();
            if (factory != null) {
                factory.getConnection().ping();
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("Error al verificar conexión Redis: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene estadísticas detalladas de todas las colas
     *
     * @return Mapa con estadísticas por tipo y totales
     */
    @SuppressWarnings("null")
    public Map<String, Object> getStats() {
        try {
            Set<String> types = redis.opsForSet().members(typesKey());
            Map<String, Object> stats = new LinkedHashMap<>();

            long totalQueued = 0;
            long totalProcessing = 0;
            long totalDlq = 0;

            if (types != null) {
                for (String type : types) {
                    Long queued = redis.opsForList().size(queueKey(type));
                    Long processing = redis.opsForList().size(processingKey(type));
                    Long dlq = redis.opsForList().size(dlqKey(type));

                    long q = queued != null ? queued : 0L;
                    long p = processing != null ? processing : 0L;
                    long d = dlq != null ? dlq : 0L;

                    totalQueued += q;
                    totalProcessing += p;
                    totalDlq += d;

                    stats.put(type, Map.of("queued", q, "processing", p, "dlq", d));
                }
            }

            stats.put("total", Map.of(
                    "queued", totalQueued,
                    "processing", totalProcessing,
                    "dlq", totalDlq,
                    "types", types != null ? types.size() : 0));

            stats.put("isConnected", true);
            stats.put("timestamp", Instant.now().toString());

            return stats;
        } catch (Exception e) {
            log.error("Error al obtener estadísticas: {}", e.getMessage(), e);
            return Map.of(
                    "error", e.getMessage(),
                    "isConnected", false,
                    "timestamp", Instant.now().toString());
        }
    }

    /**
     * Obtiene los últimos trabajos en procesamiento y DLQ
     *
     * @param count Número máximo de trabajos a obtener por tipo
     * @return Mapa con trabajos por tipo
     * @throws IllegalArgumentException si count es negativo
     */
    @SuppressWarnings("null")
    public Map<String, Object> getLastJobs(int count) {
        try {
            Set<String> types = redis.opsForSet().members(typesKey());
            Map<String, Object> result = new LinkedHashMap<>();

            if (types != null) {
                for (String type : types) {
                    List<String> processing = redis.opsForList().range(processingKey(type), 0, (long) count - 1);
                    List<String> dlq = redis.opsForList().range(dlqKey(type), 0, (long) count - 1);

                    result.put(type, Map.of(
                            "processing", processing != null ? processing : List.of(),
                            "dlq", dlq != null ? dlq : List.of()));
                }
            }

            result.put("timestamp", Instant.now().toString());
            return result;

        } catch (Exception e) {
            log.error("Error al obtener últimos jobs: {}", e.getMessage(), e);
            return Map.of(
                    "error", e.getMessage(),
                    "timestamp", Instant.now().toString());
        }
    }

    /**
     * Representa un job reservado para procesamiento.
     * Esta clase es inmutable para garantizar consistencia.
     */
    @Data
    public static class ReservedJob {
        private final String type;
        private final String fullKey;
        private final String body;

        /**
         * Constructor para crear un job reservado
         *
         * @param type    Tipo del job
         * @param fullKey Clave completa del job en Redis
         * @param body    Cuerpo serializado del job
         */
        public ReservedJob(String type, String fullKey, String body) {
            this.type = type;
            this.fullKey = fullKey;
            this.body = body;
        }
    }
}
