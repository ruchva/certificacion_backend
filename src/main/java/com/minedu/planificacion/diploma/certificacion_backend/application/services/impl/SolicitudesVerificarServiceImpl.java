package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.SolicitudesVerificarService;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.SolicitudesVerificacionRepository;
import com.minedu.planificacion.diploma.certificacion_backend.presentation.requests.SolicitudesRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SolicitudesVerificarServiceImpl implements SolicitudesVerificarService {
    private final SolicitudesVerificacionRepository solicitudesVerificacionRepository;

    @Override
    public Boolean verificar(SolicitudesRequest solicitudesRequest) {
        Boolean resutlado = solicitudesVerificacionRepository.verificar(
            solicitudesRequest.getCedulaIdentidad(),
            solicitudesRequest.getFechaNacimiento(),
            solicitudesRequest.getNombres(),
            solicitudesRequest.getPrimerApellido(),
            solicitudesRequest.getSegundoApellido(),
            solicitudesRequest.getAnioEmisionDiploma()
        );

        return resutlado;
    }
}
