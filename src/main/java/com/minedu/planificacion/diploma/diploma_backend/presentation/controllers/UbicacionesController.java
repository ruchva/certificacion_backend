package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.PaginadoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaAvanceDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaResumenDepartamentoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaResumenPorDepartamentoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaResumenPorDistritoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.UbicacionesService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.InformacionDistritoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UnidadEducativaPorRueModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.DepartamentosEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.ViewDistritos;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ubicaciones")
@RequiredArgsConstructor
public class UbicacionesController {

    private final UbicacionesService ubicacionesService;

    /**
     * Obtiene todos los departamentos
     *
     * @return Lista de departamentos
     */
    @GetMapping("/departamentos")
    public ResponseEntity<ResponseModel<List<DepartamentosEntity>>> obtenerDepartamentos() {
        return ResponseEntity.ok(ubicacionesService.obtenerDepartamentos());
    }

    /**
     * Obtiene todos los distritos
     *
     * @return Lista de todos los distritos
     */
    @GetMapping("/distritos")
    public ResponseEntity<ResponseModel<List<ViewDistritos>>> obtenerTodosLosDistritos() {
        return ResponseEntity.ok(ubicacionesService.obtenerTodosLosDistritos());
    }

    /**
     * Obtiene los distritos de un departamento específico
     *
     * @param id ID del departamento
     * @return Lista de distritos del departamento
     */
    @GetMapping("/departamentos/{id}/distritos")
    public ResponseEntity<ResponseModel<List<ViewDistritos>>> obtenerDistritos(
            @PathVariable("id") int id) {

        return ResponseEntity.ok(ubicacionesService.obtenerDistritosPorDepartamento(id));
    }

    /**
     * Lista unidades educativas por distrito
     */
    @GetMapping("/distritos/{idDistrito}/unidades-educativas")
    public ResponseEntity<ResponseModel<List<UnidadEducativaAvanceDto>>> listarUesPorDistrito(
            @PathVariable("idDistrito") int idDistrito) {

        return ResponseEntity.ok(ubicacionesService.listarAvancePorDistrito(idDistrito));
    }

    /**
     * Lista unidades educativas por departamento resumen
     */
    @GetMapping("/departamentos/{idDepartamento}/unidades-educativas/resumen")
    public ResponseEntity<ResponseModel<PaginadoDto<UnidadEducativaResumenDepartamentoDto>>> listarUesPorDepartamentoResumen(
            @PathVariable("idDepartamento") int idDepartamento,
            @RequestParam(name = "pagina", defaultValue = "1") int pagina,
            @RequestParam(name = "limite", defaultValue = "10") int limite,
            @RequestParam(name = "buscar", defaultValue = "", required = false) String buscar) {

        return ResponseEntity
                .ok(ubicacionesService.listarUesPorDepartamentoResumenPaginado(idDepartamento, pagina, limite, buscar));
    }

    /**
     * Lista unidades educativas por distrito resumen
     */
    @GetMapping("/distritos/{id}/unidades-educativas/resumen")
    public ResponseEntity<ResponseModel<PaginadoDto<UnidadEducativaResumenPorDistritoDto>>> listarUesPorDistritoResumen(
            @PathVariable("id") int idDistrito,
            @RequestParam(name = "pagina", defaultValue = "1") int pagina,
            @RequestParam(name = "limite", defaultValue = "10") int limite,
            @RequestParam(name = "buscar", defaultValue = "", required = false) String buscar) {

        return ResponseEntity
                .ok(ubicacionesService.listarUesPorDistritoResumenPaginado(idDistrito, pagina, limite, buscar));
    }

    /**
     * Informacion Unidad Educativa
     */
    @GetMapping("/unidad-educativa/{codigoRue}")
    public ResponseEntity<ResponseModel<UnidadEducativaPorRueModel>> listarUesPorDistritoResumen(
            @PathVariable("codigoRue") Integer codigoRue) {
        return ResponseEntity.ok(ubicacionesService.buscarUnidadEducativa(codigoRue));
    }

    /**
     * Informacion distrito
     */
    @GetMapping("/distrito/{idDistrito}")
    public ResponseEntity<ResponseModel<InformacionDistritoModel>> informacionDistrito(
            @PathVariable("idDistrito") Integer idDistrito) {
        return ResponseEntity.ok(ubicacionesService.buscarDistrito(idDistrito));
    }
}
