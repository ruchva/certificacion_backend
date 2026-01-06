package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.application.services.OperativoService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.presentation.requests.FirmaDigitalRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Controlador para las operaciones importantes del operativo.
 * Maneja eventos manuales y proporciona punto de entrada para tareas
 * programadas.
 *
 */
@RestController
@RequestMapping("/api/operativo")
@RequiredArgsConstructor
@Slf4j
public class OperativoController {

    private final OperativoService operativoService;
    private final Executor taskExecutor;

    /**
     * Genera las declaraciones juradas de una unidad educativa por código RUE.
     *
     * @param codigoRue Código RUE de la unidad educativa (debe ser numérico)
     * @return ResponseEntity con el resultado de la operación
     * @throws IllegalArgumentException si el RUE es inválido
     */
    @PostMapping("/declaraciones-juradas/{codigoRue}")
    public ResponseEntity<ResponseModel<Void>> generarDeclaracionesJuradasMasivasPorCodigoRue(@PathVariable int codigoRue) {

        log.info("Iniciando generación masiva de declaraciones juradas para código RUE: {}", codigoRue);

        CompletableFuture.runAsync(
            () -> {
                operativoService.generarDeclaracionJuradaMasivaPorCodigoRue(codigoRue);
                log.info("Generación masiva completada para código RUE: {}", codigoRue);
            },
            taskExecutor);

        return ResponseEntity.accepted().body(ResponseModel.exito("La generación se está procesando en segundo plano"));
    }

    /**
     * Genera las declaraciones juradas para todas las unidades educativas del sistema.
     *
     * @return ResponseEntity con el resultado de la operación
     * @throws RuntimeException si hay error en el procesamiento masivo
     */
    @PostMapping("/declaraciones-juradas/unidades-educativas")
    public ResponseEntity<ResponseModel<Void>> generarDeclaracionesJuradasMasivas() {
        log.info("Iniciando generación masiva de declaraciones juradas para todas las unidades educativas");

        CompletableFuture.runAsync(
            () -> {
                operativoService.generarDeclaracionJuradaMasiva();
                log.info("Generación masiva completada para todas las unidades educativas");
            },
            taskExecutor);

        return ResponseEntity.accepted().body(
            ResponseModel.exito("La generación masiva se está procesando en segundo plano"));
    }

    @PostMapping("/documentos/dbd-rv-003/unidad-educativa/{codigoRue}")
    public ResponseEntity<ResponseModel<String>> generarDocumentosDbdRv003UnidadEducativa(
            @PathVariable int codigoRue) {
        return ResponseEntity.ok(ResponseModel.exito("OK", operativoService.generarDocumentosDbdRv003UnidadEducativa(codigoRue)));
    }

    @PostMapping("/firmadigital/documento")
    public ResponseEntity<ResponseModel<String>> firmarDigitalConDocumento(@RequestBody FirmaDigitalRequest request) {
        return ResponseEntity.ok(ResponseModel.exito("OK", operativoService.firmarDigital(request.getCodigoPin(), request.getUrlDocumento())));
    }
}
