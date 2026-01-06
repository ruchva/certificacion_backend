package com.minedu.planificacion.diploma.diploma_backend.application.services;

import java.util.Map;

public interface TramiteParaleloService {

    /**
     * Deriva un paralelo completo a la departamental
     * Los estudiantes con documentos completos se derivan (estado D)
     * Los estudiantes sin documentos completos se marcan como observados (estado O)
     */
    Map<String, Integer> derivarParaleloCompleto(int codigoRue, String paralelo, String usuarioDerivacion);

    /**
     * Obtiene diagnóstico detallado de un paralelo
     */
    Map<String, Object> diagnosticarParalelo(int codigoRue, String paralelo);
}
