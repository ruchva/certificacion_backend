package com.minedu.planificacion.diploma.diploma_backend.application.services;

import com.minedu.planificacion.diploma.diploma_backend.domain.enums.TipoImagenEnum;

public interface TramiteEstadoService {

    /**
     * Actualiza el estado de un trámite basado en el documento subido
     */
    void actualizarEstadoPorDocumento(String codigoRude, TipoImagenEnum tipoDocumento);

    /**
     * Verifica si un estudiante puede derivarse (tiene foto y declaración jurada firmada)
     */
    boolean puedeDerivarse(String codigoRude);

    /**
     * Deriva un estudiante a la departamental
     */
    void derivarADepartamental(String codigoRude, String usuarioDerivacion);

    /**
     * Obtiene el estado actual de un trámite
     */
    String obtenerEstadoTramite(String codigoRude);

    /**
     * Verifica si un trámite tiene todos los documentos requeridos
     */
    boolean tieneDocumentosCompletos(String codigoRude);

    /**
     * Marca un estudiante como observado
     */
    void marcarComoObservado(String codigoRude, String tipoObservacion, int idObservacion, String usuarioModificacion);

    /**
     * Marcar como observacion con mensaje perzonalizado
     */
    void marcarComoObservadoCustom(String codigoRude, String tipoObservacion, String observacionMensaje, String usuarioModificacion);
}
