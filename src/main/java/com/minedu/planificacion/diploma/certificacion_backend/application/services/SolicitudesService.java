package com.minedu.planificacion.diploma.certificacion_backend.application.services;

import com.minedu.planificacion.diploma.certificacion_backend.domain.models.SolicitudesModel;
import com.minedu.planificacion.diploma.certificacion_backend.presentation.requests.SolicitudesRequest;

public interface SolicitudesService {
    SolicitudesModel insertar(SolicitudesRequest solicitudesRequest);
    SolicitudesModel verSolicitud(String codigoSolicitud);
}
