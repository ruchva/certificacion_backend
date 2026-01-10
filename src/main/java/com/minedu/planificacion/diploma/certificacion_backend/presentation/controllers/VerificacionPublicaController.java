package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.DiplomaEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.DiplomaRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/verificacion")
@RequiredArgsConstructor
public class VerificacionPublicaController {

    private final DiplomaRepository diplomaRepository;

    @GetMapping(value = "/{codigo}", produces = MediaType.TEXT_HTML_VALUE)
    public String verificarDocumento(@PathVariable("codigo") String codigo) {

        Optional<DiplomaEntity> optDiploma = diplomaRepository.findByCodigoVerificacion(codigo);

        if (optDiploma.isPresent()) {
            DiplomaEntity diploma = optDiploma.get();
            return construirHtmlExito(diploma);
        } else {
            // Devuelve HTML para un documento no encontrado
            return construirHtmlError();
        }
    }

    // Métodos privados para construir el HTML
    private String construirHtmlExito(DiplomaEntity doc) {
        return "<html><body style='font-family: sans-serif; text-align: center;'>" +
                "<h1 style='color: green;'>&#9989; Documento Válido</h1>" +
                "<p><strong>Titular:</strong> " + doc.getNombreCompleto() + "</p>" +
                "<p><strong>Emitido:</strong> " + doc.getFechaEmision() + "</p>" +
                "</body></html>";
    }

    private String construirHtmlError() {
        return "<html><body style='font-family: sans-serif; text-align: center;'>" +
                "<h1 style='color: red;'>&#10060; Documento No Válido</h1>" +
                "<p>El código de verificación no existe en nuestros registros.</p>" +
                "</body></html>";
    }
}
