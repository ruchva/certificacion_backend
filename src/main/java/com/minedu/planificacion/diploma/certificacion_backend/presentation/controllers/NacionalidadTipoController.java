package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.NacionalidadTipoService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.NacionalidadTipoModel;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.ResponseModel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/nacionalidad-tipo")
@RequiredArgsConstructor
@Slf4j
public class NacionalidadTipoController {
    private final NacionalidadTipoService nacionalidadTipoService;

    @GetMapping("")
    public ResponseEntity<ResponseModel<List<NacionalidadTipoModel>>> serviciosLista() {
        return ResponseEntity
                .ok(ResponseModel.exito("lista de nacionalidades", nacionalidadTipoService.listaNacionalidad()));
    }
}
