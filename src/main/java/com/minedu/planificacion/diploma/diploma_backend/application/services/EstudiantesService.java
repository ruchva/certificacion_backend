package com.minedu.planificacion.diploma.diploma_backend.application.services;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionEstudianteDto;

/*
 * Interfaz para el servicio de estudiantes
 */
public interface EstudiantesService {

    /**
     * Obtiene la información de un estudiante por su codigoRude
     *
     * @param codigoRude
     * @return InformacionEstudianteDto
     */
    InformacionEstudianteDto informacionEstudianteById(String codigoRude);

    /**
     * Agrega la declaración jurada de un estudiante, despues que se ha generado automaticamente
     *
     * @param codigoRude
     * @param filePath
     */
    void updateDeclaracionJurada(String codigoRude, String filePath);
}
