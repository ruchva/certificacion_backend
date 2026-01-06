package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.shared.Utils;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/gestiones")
@RequiredArgsConstructor
public class GestionesController {
    @GetMapping("")
    public ResponseEntity<ResponseModel<List<Integer>>> obtenerDeclaracionJurada() {
        return ResponseEntity.ok(ResponseModel.exito("lista de gestiones permitidos", Utils.generarRangoEnterosGestiones()));
    }
}
