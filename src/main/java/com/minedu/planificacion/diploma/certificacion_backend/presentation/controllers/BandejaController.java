package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.BandejaService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.BandejaModel;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.ResponseModel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/bandeja")
@RequiredArgsConstructor
@Slf4j
public class BandejaController {
    private final BandejaService bandejaService;

    @GetMapping("")
    public ResponseEntity<ResponseModel<List<BandejaModel>>> listaSolicitantes() {
        return ResponseEntity.ok(ResponseModel.exito("lista de solicitudes", bandejaService.lista()));
    }
}
