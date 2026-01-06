package com.minedu.planificacion.diploma.diploma_backend.application.services;

import com.minedu.planificacion.diploma.diploma_backend.domain.models.EstadisticasAdministradorModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.EstadisticasDirectorUnidadEducativaModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.EstadisticasTecnicoDistritalModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.EstadisticasTecnicoLegalizacionModel;

public interface EstadisticasService {
    EstadisticasDirectorUnidadEducativaModel obtenerEstadisticasDirectorUnidadEducativa(Long codigoRue);
    EstadisticasTecnicoDistritalModel obtenerEstadisticasTecnicoDistrital(String usuario, String rol);
    EstadisticasTecnicoLegalizacionModel obtenerEstadisticasTecnicoLegalizacion(String usuario, String rol);
    EstadisticasAdministradorModel obtenerEstadisticasAdministrador(String usuario);
    void estadisticasUpdate();
}
