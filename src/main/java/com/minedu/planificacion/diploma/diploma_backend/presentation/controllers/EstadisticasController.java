package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.application.services.EstadisticasService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.EstadisticasAdministradorModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.EstadisticasDirectorUnidadEducativaModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.EstadisticasTecnicoDistritalModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.EstadisticasTecnicoLegalizacionModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.shared.security.AuthenticationFacade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/estadisticas")
@RequiredArgsConstructor
@Slf4j
public class EstadisticasController {
    private final EstadisticasService estadisticasService;
    private final AuthenticationFacade authenticationFacade;

    @GetMapping("/unidades-educativas/{codigoRue}/estadisticas")
    public ResponseEntity<ResponseModel<EstadisticasDirectorUnidadEducativaModel>> obtenerEstadisticasUnidadesEducativas(
            @PathVariable Long codigoRue) {
        EstadisticasDirectorUnidadEducativaModel estadisticas = estadisticasService
                .obtenerEstadisticasDirectorUnidadEducativa(codigoRue);
        return ResponseEntity.ok(ResponseModel.exito("Estadisticas obtenidas exitosamente", estadisticas));
    }

    @GetMapping("/tecnico-distrital/estadisticas")
    public ResponseEntity<ResponseModel<EstadisticasTecnicoDistritalModel>> obtenerEstadisticasTecnicoDsitrital(
            Authentication authentication) {
        String usuario = authentication.getPrincipal().toString();
        String rol = authenticationFacade.getCurrentRole(authentication).orElse("");

        EstadisticasTecnicoDistritalModel estadisticas = estadisticasService
                .obtenerEstadisticasTecnicoDistrital(usuario, rol);
        return ResponseEntity.ok(ResponseModel.exito("Estadisticas obtenidas exitosamente", estadisticas));
    }

    @GetMapping("/tecnico-legalizacion/estadisticas")
    public ResponseEntity<ResponseModel<EstadisticasTecnicoLegalizacionModel>> obtenerEstadisticasTecnicoLegalizacion(
            Authentication authentication) {
        String usuario = authentication.getPrincipal().toString();
        String rol = authenticationFacade.getCurrentRole(authentication).orElse("");

        EstadisticasTecnicoLegalizacionModel estadisticas = estadisticasService
                .obtenerEstadisticasTecnicoLegalizacion(usuario, rol);
        return ResponseEntity.ok(ResponseModel.exito("Estadisticas obtenidas exitosamente", estadisticas));
    }

    @GetMapping("/responsable-legalizacion/estadisticas")
    public ResponseEntity<ResponseModel<EstadisticasTecnicoLegalizacionModel>> obtenerEstadisticasJefeLegalizacion(
            Authentication authentication) {
        String usuario = authentication.getPrincipal().toString();
        String rol = authenticationFacade.getCurrentRole(authentication).orElse("");

        EstadisticasTecnicoLegalizacionModel estadisticas = estadisticasService
                .obtenerEstadisticasTecnicoLegalizacion(usuario, rol);
        return ResponseEntity.ok(ResponseModel.exito("Estadisticas obtenidas exitosamente", estadisticas));
    }

    @GetMapping("/director-departamental/estadisticas")
    public ResponseEntity<ResponseModel<EstadisticasTecnicoLegalizacionModel>> obtenerEstadisticasDirectorDepartamental(
            Authentication authentication) {
        String usuario = authentication.getPrincipal().toString();
        String rol = authenticationFacade.getCurrentRole(authentication).orElse("");

        EstadisticasTecnicoLegalizacionModel estadisticas = estadisticasService
                .obtenerEstadisticasTecnicoLegalizacion(usuario, rol);
        return ResponseEntity.ok(ResponseModel.exito("Estadisticas obtenidas exitosamente", estadisticas));
    }

    @GetMapping("/administrador/estadisticas")
    public ResponseEntity<ResponseModel<EstadisticasAdministradorModel>> obtenerEstadisticasAdministrador(
            Authentication authentication) {
        String usuario = authentication.getPrincipal().toString();

        EstadisticasAdministradorModel estadisticas = estadisticasService.obtenerEstadisticasAdministrador(usuario);
        return ResponseEntity.ok(ResponseModel.exito("Estadisticas obtenidas exitosamente", estadisticas));
    }

    @GetMapping("/administrador/estadisticas/update")
    public ResponseEntity<ResponseModel> obtenerEstadisticasUpdate(Authentication authentication) {
        estadisticasService.estadisticasUpdate();
        return ResponseEntity.ok(ResponseModel.exito("Estadisticas actualizadas correctamente"));
    }
}
