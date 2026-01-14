package com.minedu.planificacion.diploma.certificacion_backend.application.services;

import com.minedu.planificacion.diploma.certificacion_backend.presentation.requests.SolicitudesRequest;

public interface SolicitudesVerificarService {
    Boolean verificar(SolicitudesRequest solicitudesRequest);
}
