package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.minedu.planificacion.diploma.certificacion_backend.application.dto.SoftkeyTokenResponse;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.VerifySoftkeyPinRequest;
import com.minedu.planificacion.diploma.certificacion_backend.application.services.SoftkeyTokenService;
import com.minedu.planificacion.diploma.certificacion_backend.application.services.UsuarioPersonalService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.SoftkeyTokenModel;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.UsuarioPersonaModel;
import com.minedu.planificacion.diploma.certificacion_backend.shared.security.AuthenticationFacade;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/softkeys")
@RequiredArgsConstructor
public class SoftkeyTokenController {

    private final SoftkeyTokenService softkeyTokenService;
    private final UsuarioPersonalService usuarioPersonalService;
    private final AuthenticationFacade authenticationFacade;

    @PostMapping(value = "/subir", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ResponseModel<SoftkeyTokenResponse>> subirToken(
            @RequestParam("archivo") MultipartFile archivo,
            Authentication authentication) {

        String username = authentication.getName();
        String rol = authenticationFacade.getCurrentRole(authentication).orElse("");
        Integer idDepartamento = obtenerIdDepartamentoUsuario(username, rol);

        SoftkeyTokenModel model = softkeyTokenService.subirToken(username, idDepartamento, archivo);
        return ResponseEntity.ok(ResponseModel.exito("Certificado registrado", SoftkeyTokenResponse.fromModel(model)));
    }

    @PostMapping("/verificar-pin")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ResponseModel<Boolean>> verificarPin(
            @Valid @RequestBody VerifySoftkeyPinRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        boolean valido = softkeyTokenService.verificarPin(username, request.getPin());
        if (!valido) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ResponseModel.error("El PIN no coincide con el certificado configurado",
                            HttpStatus.BAD_REQUEST.value()));
        }
        return ResponseEntity.ok(ResponseModel.exito("PIN validado"));
    }

    private Integer obtenerIdDepartamentoUsuario(String username, String rol) {
        UsuarioPersonaModel userInfo = usuarioPersonalService.buscar(username, rol);
        if (userInfo == null || userInfo.getIdDepartamento() == null) {
            throw new IllegalArgumentException(
                    "No se encontró información del departamento para el usuario autenticado.");
        }
        return Math.toIntExact(userInfo.getIdDepartamento());
    }
}
