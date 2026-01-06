package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.application.services.SincronizarEstudiantesTramitesService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/sincronizar")
@RequiredArgsConstructor
public class SincronizarEstudiantesTramites {
    private final SincronizarEstudiantesTramitesService sincronizarEstudiantesTramitesService;
    @GetMapping("/estudiantes-tramites")
    public ResponseEntity<ResponseModel> sincronizarEstudiantesTramites() {
        sincronizarEstudiantesTramitesService.sincronizarEstudiantesTramites();
        return ResponseEntity.ok(ResponseModel.exito("ok"));
    }
}
