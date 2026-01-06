package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.application.services.PeriodosService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.PeriodoUpdateModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.PeriodosModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.shared.Utils;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/periodo")
@Slf4j
public class PeriodosController {
    @Autowired
    private PeriodosService periodosService;

    @GetMapping()
    public ResponseEntity<ResponseModel<List<PeriodosModel>>> getPeriodos() {
        try {
            return ResponseEntity.ok(ResponseModel.exito(
                "Lista de periodos",
                periodosService.lista()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ResponseModel.error(
        "Error tienes que verrificar los datos",
                HttpStatus.NOT_FOUND.value())
            );
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseModel<PeriodosModel>> getPeriodoId(
        @PathVariable Integer id
    ) {
        PeriodosModel periodo = periodosService.periodoId(id);

        if (periodo.getId() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ResponseModel.error("no se encontro el periodo", HttpStatus.NOT_FOUND.value())
            );
        }

        return ResponseEntity.ok(ResponseModel.exito("Periodo", periodo));
    }

    @PostMapping("/{id}")
    public ResponseEntity<ResponseModel<PeriodosModel>> updateFechasInicioFin(
        @PathVariable Integer id,
        @RequestBody PeriodoUpdateModel fechas
    ) {
        try {
            if (!Utils.validarFecha(fechas.getInicio()) || !Utils.validarFecha(fechas.getFin())) {
                return ResponseEntity.ok(ResponseModel.error("el formato de fecha es incorrecto", HttpStatus.NOT_FOUND.value()));
            }

            Integer resultado = periodosService.periodoUpdateId(id, fechas);

            if (resultado == 0) {
                return ResponseEntity.ok(ResponseModel.exito("no se actualizo el periodo", null));
            }

            return ResponseEntity.ok(ResponseModel.exito("Periodo actualizado correctamente", periodosService.periodoId(id)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ResponseModel.error("Error tienes que verrificar los datos", HttpStatus.NOT_FOUND.value())
            );
        }
    }
}
