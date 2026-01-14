package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.PreciosService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.PreciosModel;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.certificacion_backend.presentation.requests.precios.PreciosInsertRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {
	private final PreciosService preciosService;

    @GetMapping("/precios")
	public ResponseEntity<ResponseModel<List<PreciosModel>>> listar(
		@Valid @RequestBody PreciosInsertRequest request
	) {
		return ResponseEntity.ok(ResponseModel.exito("servicio creado", preciosService.listaPrecios()));
	}

    @PostMapping("/precios")
	public ResponseEntity<ResponseModel<PreciosModel>> crear(
		@Valid @RequestBody PreciosInsertRequest request
	) {
		return ResponseEntity.ok(ResponseModel.exito("servicio creado", preciosService.crear(request)));
	}

	@PutMapping("/precios/{idPrecio}")
	public ResponseEntity<ResponseModel<PreciosModel>> actualizar(
		@Positive(message = "El ID debe ser un número positivo")
		@PathVariable Long idPrecio,
        @Valid @RequestBody PreciosInsertRequest request
	) {
		return ResponseEntity.ok(ResponseModel.exito("servicio actualizado", preciosService.actualizar(idPrecio, request)));
	}
	
	@DeleteMapping("/precios/{idPrecio}")
	public ResponseEntity<ResponseModel<PreciosModel>> eliminar(
        @Positive(message = "El ID debe ser un número positivo")
		@PathVariable Long idPrecio
    ) {
		return ResponseEntity.ok(ResponseModel.exito("servicio eliminado", preciosService.eliminar(idPrecio)));
	}
}