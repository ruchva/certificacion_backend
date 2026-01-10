package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.http;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minedu.planificacion.diploma.certificacion_backend.domain.interfaces.HttpService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.config.AppConfig;

/**
 * Implementación del servicio de HTTP
 */
@Service
public class HttpClientImpl implements HttpService {

    private final AppConfig appConfig;
    private final HttpClient client;
    private final ObjectMapper mapper;
    private static final Logger logger = LoggerFactory.getLogger(HttpClientImpl.class);

    public HttpClientImpl(AppConfig appConfig) {
        this.appConfig = appConfig;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.mapper = new ObjectMapper();
    }

    @Override
    public <B, T> ResponseModel<T> executePostRequest(String baseUrl, String path, B body, Class<T> responseType) {
        try {
            String url = baseUrl + path;
            String json = (body == null) ? "{}" : mapper.writeValueAsString(body);

            HttpRequest request = HttpRequest.newBuilder()
                    .version(HttpClient.Version.HTTP_1_1)
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(120))
                    .header("Authorization", "Bearer " + appConfig.getToken())
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();

            if ((status == 204) || (responseType == Void.class || responseType == void.class)) {
                if (status >= 200 && status < 300) {
                    return ResponseModel.exito("SUCCESS");
                } else {
                    return ResponseModel.error("HTTP " + status + " al llamar " + path, status);
                }
            }

            if (status < 200 || status >= 300) {
                return ResponseModel.error(
                        "HTTP " + status + " al llamar " + path
                                + (response.body() != null ? (": " + response.body()) : ""),
                        status);
            }

            T data = null;
            String bodyStr = response.body();
            if (bodyStr != null && !bodyStr.isBlank()) {
                data = mapper.readValue(bodyStr, responseType);
            }

            return ResponseModel.exito("SUCCESS", data);

        } catch (Exception e) {
            return ResponseModel.error("Error HTTP POST: " + e.getMessage(), 500);
        }
    }

    @Override
    public <B, T> ResponseModel<T> executePostRequest(String baseUrl, String path, B body,
            TypeReference<T> responseType) {
        try {
            String url = baseUrl + path;
            String json = (body == null) ? "{}" : mapper.writeValueAsString(body);

            HttpRequest request = HttpRequest.newBuilder()
                    .version(HttpClient.Version.HTTP_1_1)
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Bearer " + appConfig.getToken())
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();

            if ((status == 204) || (responseType.getType().equals(Void.class))) {
                return (status >= 200 && status < 300)
                        ? ResponseModel.exito("SUCCESS")
                        : ResponseModel.error("HTTP " + status + " al llamar " + path, status);
            }

            if (status < 200 || status >= 300) {
                return ResponseModel.error("HTTP " + status + " al llamar " + path
                        + (response.body() != null ? (": " + response.body()) : ""), status);
            }

            T data = null;
            String bodyStr = response.body();
            if (bodyStr != null && !bodyStr.isBlank()) {
                data = mapper.readValue(bodyStr, responseType);
            }

            return ResponseModel.exito("SUCCESS", data);

        } catch (Exception e) {
            return ResponseModel.error("Error HTTP POST: " + e.getMessage(), 500);
        }
    }

}
