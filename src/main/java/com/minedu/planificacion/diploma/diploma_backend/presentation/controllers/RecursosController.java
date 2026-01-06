package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.CargaDocumentoFirmadoDTO;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.CargaDocumentoFirmadoRezagadoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.CargaDocumentoRevisionDTO;
import com.minedu.planificacion.diploma.diploma_backend.application.services.CargaImagenService;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.TipoCargaArchivosEnum;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UrlModel;
import com.minedu.planificacion.diploma.diploma_backend.shared.security.AuthenticationFacade;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/recursos")
@RequiredArgsConstructor
public class RecursosController {
    private final CargaImagenService cargaImagenService;
    private final AuthenticationFacade authenticationFacade;

    /*
     * Endpoint para obtener una imagen de un estudiante
     *
     * @param filePath
     *
     * @return ResponseEntity<String>
     */
    @GetMapping
    public ResponseEntity<ResponseModel<String>> verImagenEstudiante(@RequestParam String filePath) {
        return ResponseEntity.accepted().body(ResponseModel.exito("OK", cargaImagenService.verImagen(filePath)));
    }

    /**
     * Endpoint para cargar un archivo
     *
     * @param tipo
     * @param datos
     * @param archivo
     * @param authentication
     * @return
     */

    @PostMapping(value = "/cargar-archivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseModel<UrlModel>> cargarArchivo(
            @RequestParam TipoCargaArchivosEnum tipo,
            @ModelAttribute CargaDocumentoRevisionDTO datos,
            @RequestParam("archivo") MultipartFile archivo,
            Authentication authentication) {
        try {
            String usuario = authentication.getName();
            String rol = authenticationFacade.getCurrentRole(authentication).orElse("");

            return ResponseEntity.status(HttpStatus.OK).body(ResponseModel.exito("archivo",
                    cargaImagenService.cargarArchivo(usuario, rol, tipo, datos, archivo)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(ResponseModel.error("Error al cargar el archivo", HttpStatus.NOT_FOUND.value()));
        }
    }

    @PostMapping(value = "/cargar-acta", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseModel<UrlModel>> cargarActaFirmadaDigitalmente(
            @RequestParam TipoCargaArchivosEnum tipo,
            @RequestPart("datos") CargaDocumentoFirmadoDTO datos,
            @RequestPart("archivo") MultipartFile archivo,
            Authentication authentication) {
        try {
            String usuario = authentication.getName();
            String rol = authenticationFacade.getCurrentRole(authentication).orElse("");

            return ResponseEntity.status(HttpStatus.OK).body(ResponseModel.exito("archivo",
                    cargaImagenService.cargarArchivoActa(usuario, rol, tipo, datos, archivo)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(ResponseModel.error("Error al cargar el archivo", HttpStatus.NOT_FOUND.value()));
        }
    }
}
