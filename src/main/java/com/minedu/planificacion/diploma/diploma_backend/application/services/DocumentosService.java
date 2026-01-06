package com.minedu.planificacion.diploma.diploma_backend.application.services;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.ActaAutorizacionDistritoDto;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UrlModel;

public interface DocumentosService {
    UrlModel declaracionJuradaRevisionTramites(int codigoRue, String paralelo);
    UrlModel actaAutorizacionEmisionDiplomas(int idDistrito, String rol);
    UrlModel formularioEntregaRecepcion(int codigoRue);
    ActaAutorizacionDistritoDto obtenerDatosActaAutorizacion(int idDistrito, String estadoMatricula);
}
