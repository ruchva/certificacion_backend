package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.ServiciosService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.ServiciosModel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/servicios")
@RequiredArgsConstructor
@Slf4j
public class ServiciosController {
	private final ServiciosService serviciosService;

	@GetMapping("")
	public ResponseEntity<ResponseModel<List<ServiciosModel>>> serviciosLista() {
		return ResponseEntity.ok(ResponseModel.exito("lista de servicios", serviciosService.lista()));
	}
}
