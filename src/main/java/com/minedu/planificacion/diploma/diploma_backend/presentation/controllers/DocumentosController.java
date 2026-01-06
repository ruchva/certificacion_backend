package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.application.services.DocumentosService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UrlModel;
import com.minedu.planificacion.diploma.diploma_backend.shared.security.AuthenticationFacade;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/documentos")
@RequiredArgsConstructor
public class DocumentosController {
    @Autowired
    private final DocumentosService documentosService;

    private final AuthenticationFacade authenticationFacade;

    @GetMapping("/declaracion-jurada-revision-tramites/unidad-educativa/{codigoRue}")
    public ResponseEntity<ResponseModel<UrlModel>> obtenerEstudiantesPorParalelo(
        @PathVariable("codigoRue") int codigoRue,
        @RequestParam(name = "paralelo", defaultValue = "A") String paralelo
    ) {
        return ResponseEntity.ok(ResponseModel.exito("Documento generado", documentosService.declaracionJuradaRevisionTramites(codigoRue, paralelo)));
    }

    @GetMapping("/acta-autorizacion-emision-diplomas/distrito/{idDistrito}")
    public ResponseEntity<ResponseModel<UrlModel>> actaAutorizacionEmisionDiplomas(@PathVariable int idDistrito, Authentication authentication) {
        String rol = authenticationFacade.getCurrentRole(authentication).orElse("");
        return ResponseEntity.ok(ResponseModel.exito("Documento generado", documentosService.actaAutorizacionEmisionDiplomas(idDistrito, rol)));
    }

    @GetMapping("/formulario-entrega-recepcion/unidad-educativa/{codigoRue}")
    public ResponseEntity<ResponseModel<UrlModel>> formularioEntregaRecepcionUnidadEducativa(@PathVariable int codigoRue) {
        return ResponseEntity.ok(ResponseModel.exito("Documento generado", documentosService.formularioEntregaRecepcion(codigoRue)));
    }
}
