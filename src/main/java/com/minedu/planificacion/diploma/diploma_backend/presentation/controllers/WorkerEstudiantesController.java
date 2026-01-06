package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.EstudiantesService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/worker/documentos/estudiantes")
@RequiredArgsConstructor
public class WorkerEstudiantesController {
    private static final String MSG_INFO_ESTUDIANTE = "Informacion del estudiante con rude ";
    private static final String MSG_DECLARACION_JURADA_ACTUALIZADA = "Declaración jurada actualizada";

    private final EstudiantesService estudiantesService;

    /*
     * Endpoint para obtener la información de un estudiante
     *
     * @param codigoRudeEstudiante
     *
     * @return ResponseEntity<InformacionEstudianteDto>
     */
    @GetMapping("/{codigoRudeEstudiante}")
    public ResponseEntity<ResponseModel<InformacionEstudianteDto>> verInformacionEstudiante(
            @PathVariable String codigoRudeEstudiante) {
        return ResponseEntity.ok(
                ResponseModel.exito(
                        MSG_INFO_ESTUDIANTE + codigoRudeEstudiante,
                        estudiantesService.informacionEstudianteById(codigoRudeEstudiante)));
    }

    /*
     * Endpoint para actualizar la declaración jurada de un estudiante
     *
     * @param codigoRude
     *
     * @param body
     *
     * @return
     */
    @PostMapping("/{codigoRude}/update-declaracion-jurada")
    public ResponseEntity<ResponseModel<Void>> updateDeclaracionJurada(
            @PathVariable String codigoRude,
            @RequestBody Map<String, String> body) {
        estudiantesService.updateDeclaracionJurada(codigoRude, body.get("pdfPath"));
        return ResponseEntity.status(HttpStatus.OK).body(ResponseModel.exito(MSG_DECLARACION_JURADA_ACTUALIZADA));
    }
}
