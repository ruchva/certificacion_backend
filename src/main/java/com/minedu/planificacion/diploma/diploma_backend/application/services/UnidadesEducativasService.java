package com.minedu.planificacion.diploma.diploma_backend.application.services;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.PersonasDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaEstadisticaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.presentation.responses.UnidadesEducativasDescargarDeclaracionJuaradaResponse;
import com.minedu.planificacion.diploma.diploma_backend.presentation.responses.UnidadesEducativasResponse;

public interface UnidadesEducativasService {
    /**
     * Obtiene las unidades educativas asociadas a un usuario por su nombre de
     * usuario
     * 
     * @param userName
     * @return
     */
    PersonasDto obtenerUnidadesEducativasPorUserName(String userName, Long idRolActivo);

    UnidadesEducativasResponse obtenerEstudiantesFormateadosFilter(String userName, int codigoRue, String idParalelo,
            Integer limit, Integer index,
            String search);

    ResponseModel<UnidadesEducativasDescargarDeclaracionJuaradaResponse> obtenerEstudiantesPorParalelo(int codigoRue,
            String paralelo, String rude);

    UnidadEducativaEstadisticaDto obtenerEstadisticas(int codigoRue);

    UnidadEducativaEstudianteDto getEstudiantes(int codigoRue);
}
