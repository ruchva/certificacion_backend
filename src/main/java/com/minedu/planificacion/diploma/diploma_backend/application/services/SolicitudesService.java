package com.minedu.planificacion.diploma.diploma_backend.application.services;

import com.minedu.planificacion.diploma.diploma_backend.domain.models.SolicitudesModel;
import com.minedu.planificacion.diploma.diploma_backend.presentation.requests.SolicitudesRequest;

public interface SolicitudesService {
    SolicitudesModel insertar(SolicitudesRequest solicitudesRequest);
}
