package com.minedu.planificacion.diploma.certificacion_backend.domain.interfaces;

import com.fasterxml.jackson.core.type.TypeReference;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.ResponseModel;

/**
 * Interfaz para el servicio de HTTP
 */
public interface HttpService {
    /**
     * Ejecuta una petición POST
     *
     * @param baseUrl      URL base del servicio
     * @param path         Ruta específica del endpoint
     * @param body         Cuerpo de la petición
     * @param responseType Tipo de respuesta esperada
     * @return Respuesta de la API envuelta en ApiResponseModel
     */
    <B, T> ResponseModel<T> executePostRequest(String baseUrl, String path, B body, Class<T> responseType);

    <B, T> ResponseModel<T> executePostRequest(String baseUrl, String path, B body, TypeReference<T> responseType);
}
