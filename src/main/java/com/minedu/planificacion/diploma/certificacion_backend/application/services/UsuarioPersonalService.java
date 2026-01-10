package com.minedu.planificacion.diploma.certificacion_backend.application.services;

import java.util.List;

import com.minedu.planificacion.diploma.certificacion_backend.domain.models.UsuarioPersonaModel;

public interface UsuarioPersonalService {
    UsuarioPersonaModel buscar(String usuario, String rol);

    List<UsuarioPersonaModel> buscarRol(String rol);
}
