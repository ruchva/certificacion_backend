package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.SolicitudesService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.SolicitudesModel;
import com.minedu.planificacion.diploma.certificacion_backend.presentation.requests.SolicitudesRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/solicitudes")
@RequiredArgsConstructor
@Slf4j
public class SolicitudesController {
    @Autowired
    private SolicitudesService solicitudesService;

    @PostMapping("")
    public ResponseEntity<ResponseModel<SolicitudesModel>> crearSolicitud(@RequestBody SolicitudesRequest solicitudesRequest) {
        return ResponseEntity.ok(ResponseModel.exito("solicitud registrada", solicitudesService.insertar(solicitudesRequest)));
    }

    @GetMapping("/{codigoSolicitud}")
    public ResponseEntity<ResponseModel<SolicitudesModel>> verSolicitud(
        @PathVariable String codigoSolicitud
    ) {
        return ResponseEntity.ok(ResponseModel.exito("solicitud registrada", solicitudesService.verSolicitud(codigoSolicitud)));
    }
}
