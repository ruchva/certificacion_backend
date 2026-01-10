package com.minedu.planificacion.diploma.certificacion_backend.application.services;

import org.springframework.web.multipart.MultipartFile;

import com.minedu.planificacion.diploma.certificacion_backend.domain.models.SoftkeyTokenModel;

public interface SoftkeyTokenService {

    SoftkeyTokenModel subirToken(String username, Integer idDepartamento, MultipartFile archivo);

    boolean verificarPin(String username, String pin);
}
