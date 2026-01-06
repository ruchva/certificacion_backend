package com.minedu.planificacion.diploma.diploma_backend.application.services;

/**
 * Servicio para operaciones operativas del sistema de diplomas.
 *
 */
public interface OperativoService {

    /**
     * Genera declaraciones juradas de forma masiva para una unidad educativa
     * específica.
     *
     * @param codigoRue Código RUE de la unidad educativa (no puede ser null o vacío)
     * @throws IllegalArgumentException si el código RUE es inválido
     * @throws RuntimeException         si ocurre un error durante el procesamiento
     */
    void generarDeclaracionJuradaMasivaPorCodigoRue(int codigoRue);

    /**
     * Genera declaraciones juradas de forma masiva para todas las unidades
     * educativas.
     *
     * @throws RuntimeException si ocurre un error durante el procesamiento
     */
    void generarDeclaracionJuradaMasiva();

    String generarDocumentosDbdRv003UnidadEducativa(int codigoRue);

    /**
     * Firma digitalmente un documento específico usando el código PIN y la URL del documento.
     *
     * @param codigoPin Código PIN para la firma digital
     * @param urlDocumento URL del documento a firmar
     * @return URL del documento firmado o null si hay error
     */
    String firmarDigital(String codigoPin, String urlDocumento);

    /**
     * Encola un trabajo de generacion de Declaración Jurada para todos los
     * estudiantes de una unidad educativa específica.
     *
     * @param codigoRue Codigo RUE de la unidad educativa
     * @return Numero de estudiantes encolados para el procesamiento
     */
    int encolarTrabajosDeclaracionJuradaPorColegio(int codigoRue);
}
