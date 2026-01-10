package com.minedu.planificacion.diploma.certificacion_backend.application.services;

import java.util.List;

import com.minedu.planificacion.diploma.certificacion_backend.application.dto.PermisoModuloTypeDto;

public interface ModuloService {

    List<PermisoModuloTypeDto> obtenerModulosSubmodulos(String rol);
}
