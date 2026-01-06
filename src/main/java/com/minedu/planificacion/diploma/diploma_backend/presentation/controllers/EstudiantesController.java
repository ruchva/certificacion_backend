package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.DeclaracionJuradaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.CargaImagenService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.DeclaracionJuradaService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.EstudiantesService;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.TipoImagenEnum;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.presentation.responses.EstudiantesImagenDigitalResponse;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/estudiantes")
@RequiredArgsConstructor
public class EstudiantesController {
    private static final String MSG_INFO_ESTUDIANTE = "Informacion del estudiante con rude ";
    private static final String MSG_TIPO_INVALIDO = "Tipo inválido. Use: declaracion_jurada o declaracion_jurada_firmada o fotografia";
    private static final String MSG_DECLARACION_JURADA_ACTUALIZADA = "Declaración jurada actualizada";

    private final DeclaracionJuradaService declaracionJuradaService;
    private final CargaImagenService cargaImagenService;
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
     * Endpoint para obtener la declaración jurada de un estudiante
     *
     * @param codigoRude
     *
     * @return ResponseEntity<DeclaracionJuradaModel>
     */
    @GetMapping("/declaracion-jurada/{codigoRude}")
    public ResponseEntity<DeclaracionJuradaDto> obtenerDeclaracionJurada(@PathVariable String codigoRude) {
        return ResponseEntity.status(HttpStatus.OK).body(declaracionJuradaService.declaracionJurada(codigoRude));
    }

    /*
     * Endpoint para cargar una imagen de un estudiante
     *
     * @param codigoRude Código RUDE del estudiante
     *
     * @param tipo Tipo de imagen: "declaracion-jurada" o "fotografia"
     *
     * @param archivo Archivo de imagen a cargar
     *
     * @return ResponseEntity<EstudiantesImagenDigitalResponseModel>
     */
    @PostMapping(value = "/{codigoRude}/cargar-imagen/{tipo}", consumes = "multipart/form-data")
    public ResponseEntity<EstudiantesImagenDigitalResponse> cargarImagen(
            @PathVariable String codigoRude,
            @PathVariable @Schema(allowableValues = { "DECLARACION_JURADA", "FOTOGRAFIA", "DECLARACION_JURADA_FIRMADA" }) String tipo,
            @RequestParam("archivo") @Parameter(description = "Archivo de imagen a cargar") MultipartFile archivo) {

        TipoImagenEnum tipoImagen = TipoImagenEnum.fromString(tipo);
        if (tipoImagen == null) {
            EstudiantesImagenDigitalResponse response = new EstudiantesImagenDigitalResponse();
            response.setMensaje(MSG_TIPO_INVALIDO);
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.status(HttpStatus.OK).body(cargaImagenService.cargarImagenes(codigoRude, tipoImagen, archivo));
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
