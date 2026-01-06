package com.minedu.planificacion.diploma.diploma_backend.application.services;

import java.util.List;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.PaginadoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaAvanceDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaResumenDepartamentoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaResumenPorDistritoDto;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.InformacionDistritoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UnidadEducativaPorRueModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.DepartamentosEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.ViewDistritos;

public interface UbicacionesService {

    /**
     * Obtiene todos los departamentos
     * 
     * @return ResponseModel con lista de departamentos
     */
    ResponseModel<List<DepartamentosEntity>> obtenerDepartamentos();

    /**
     * Obtiene todos los distritos
     * 
     * @return ResponseModel con lista de todos los distritos
     */
    ResponseModel<List<ViewDistritos>> obtenerTodosLosDistritos();

    /**
     * Obtiene los distritos por departamento
     * 
     * @param idDepartamento ID del departamento
     * @return ResponseModel con lista de distritos
     */
    ResponseModel<List<ViewDistritos>> obtenerDistritosPorDepartamento(int idDepartamento);

    /**
     * Lista avance por distrito
     * 
     * @param idDistrito ID del distrito
     * @return ResponseModel con lista de avance
     */
    ResponseModel<List<UnidadEducativaAvanceDto>> listarAvancePorDistrito(int idDistrito);

    /**
     * Lista unidades educativas por departamento resumen con paginación
     * 
     * @param idDepartamento ID del departamento
     * @param pagina         Número de página
     * @param limite         Límite de registros por página
     * @return ResponseModel con respuesta paginada
     */
    ResponseModel<PaginadoDto<UnidadEducativaResumenDepartamentoDto>> listarUesPorDepartamentoResumenPaginado(
            int idDepartamento, int pagina, int limite, String buscar);

    /**
     * Lista unidades educativas por distrito resumen con paginación
     * 
     * @param idDistrito ID del distrito
     * @param pagina     Número de página
     * @param limite     Límite de registros por página
     * @param busqueda   Texto de búsqueda (opcional)
     * @return ResponseModel con respuesta paginada
     */
    ResponseModel<PaginadoDto<UnidadEducativaResumenPorDistritoDto>> listarUesPorDistritoResumenPaginado(int idDistrito,
            int pagina, int limite, String buscar);

    ResponseModel<UnidadEducativaPorRueModel> buscarUnidadEducativa(Integer rue);

    ResponseModel<InformacionDistritoModel> buscarDistrito(Integer rue);
}
