package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.UnidadesEducativasService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/worker/documentos/unidades-educativas")
@RequiredArgsConstructor
@Slf4j
public class WorkerUnidadesEducativasController {

    private final UnidadesEducativasService unidadesEducativasService;

    @GetMapping("/{codigoRue}/estudiantes")
    public ResponseEntity<ResponseModel<UnidadEducativaEstudianteDto>> obtenerEstudiantes(
            @PathVariable int codigoRue) {
        UnidadEducativaEstudianteDto estudiantes = unidadesEducativasService.getEstudiantes(codigoRue);
        return ResponseEntity.ok(ResponseModel.exito("Estudiantes obtenidos exitosamente", estudiantes));
    }
}
