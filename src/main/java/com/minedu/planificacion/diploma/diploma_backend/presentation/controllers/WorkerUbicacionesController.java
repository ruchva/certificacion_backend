package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.application.services.UbicacionesService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UnidadEducativaPorRueModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.DepartamentosEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.ViewDistritos;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/worker/documentos/ubicaciones")
@RequiredArgsConstructor
public class WorkerUbicacionesController {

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

    @GetMapping("/unidad-educativa/{codigoRue}")
    public ResponseEntity<ResponseModel<UnidadEducativaPorRueModel>> obtenerUnidadEducativa(
            @PathVariable Integer codigoRue) {
        return ResponseEntity.ok(ubicacionesService.buscarUnidadEducativa(codigoRue));
    }
}
