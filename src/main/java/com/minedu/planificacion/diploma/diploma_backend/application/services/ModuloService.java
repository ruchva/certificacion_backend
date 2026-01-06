package com.minedu.planificacion.diploma.diploma_backend.application.services;

import java.util.ArrayList;
import java.util.List;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.ParaleloTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.PermisoModuloTypeDto;

public interface ModuloService {

    List<PermisoModuloTypeDto> obtenerModulosSubmodulos(String rol);
    List<ParaleloTypeDto> obtenerParalelosDirector(int idUsuario, int cod_sie_ue);
    ArrayList<String> obtenerUEDirector(int idUsuario);

}
