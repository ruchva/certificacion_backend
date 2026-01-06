package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.application.services.DiplomaService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.DiplomaEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.DiplomaRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/verificacion")
@RequiredArgsConstructor
public class VerificacionPublicaController {

    private final DiplomaRepository diplomaRepository;
    private final DiplomaService diplomaService;

    @PostMapping("/diploma")
    public ResponseEntity<ResponseModel<String>> verificarYEnviarDiploma(@RequestBody Map<String, String> payload) {
        String documentoIdentidad = payload.get("documentoIdentidad");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate fechaNacimiento = LocalDate.parse(payload.get("fechaNacimiento"), formatter);
        String email = payload.get("email");

        boolean enviado = diplomaService.enviarDiplomaVerificadoPorEmail(documentoIdentidad, fechaNacimiento, email);

        if (enviado) {
            return ResponseEntity.ok(ResponseModel.exito("Si los datos son correctos, se ha enviado un correo electrónico con el enlace de descarga del diploma.", null));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ResponseModel.error("No se encontró un diploma con los datos proporcionados o el diploma no está disponible para descarga.", HttpStatus.NOT_FOUND.value()));
        }
    }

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
