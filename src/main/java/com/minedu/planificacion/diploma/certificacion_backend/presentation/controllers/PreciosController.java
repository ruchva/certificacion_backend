package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.PreciosService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.PreciosModel;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.ResponseModel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/precios")
@RequiredArgsConstructor
@Slf4j
public class PreciosController {
	private final PreciosService preciosService;

	@GetMapping("")
	public ResponseEntity<ResponseModel<List<PreciosModel>>> serviciosLista() {
		return ResponseEntity.ok(ResponseModel.exito("lista de servicios", preciosService.listaPrecios()));
	}
}