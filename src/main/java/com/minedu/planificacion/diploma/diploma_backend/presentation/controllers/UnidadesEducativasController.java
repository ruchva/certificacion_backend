package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.PaginacionRequestDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.PersonasDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaEstadisticaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaEstudianteDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.TramiteParaleloService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.UnidadesEducativasService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.impl.JwtServiceImpl;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.presentation.responses.UnidadesEducativasDescargarDeclaracionJuaradaResponse;
import com.minedu.planificacion.diploma.diploma_backend.presentation.responses.UnidadesEducativasResponse;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/unidades-educativas")
@RequiredArgsConstructor
@Slf4j
public class UnidadesEducativasController {
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String ROL_DIRECTOR = "9";

    private final UnidadesEducativasService unidadesEducativasService;
    private final TramiteParaleloService tramiteParaleloService;
    private final JwtServiceImpl jwtService;

    /**
     * Obtiene la lista de unidades educativas para el usuario autenticado
     *
     * @return ResponseEntity con la información de personas asociadas
     */
    @GetMapping("/lista")
    public ResponseEntity<ResponseModel<PersonasDto>> obtenerListaUnidadesEducativas(HttpServletRequest request, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            log.warn("Intento de acceso sin autenticación para la ruta /lista");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ResponseModel.error("No autenticado", HttpStatus.UNAUTHORIZED.value()));
        }

        String userName = authentication.getName();
        String idRolActivo = extraerRolActivo(request);

        PersonasDto persona = null;
        if (ROL_DIRECTOR.equals(idRolActivo)) {
            log.debug("Usuario {} con rol {} accediendo a unidades educativas", userName, idRolActivo);
            persona = unidadesEducativasService.obtenerUnidadesEducativasPorUserName(userName, Long.valueOf(ROL_DIRECTOR));
        }

        if (persona == null) {
            log.warn("No se encontraron unidades educativas para el usuario {} o el rol {} no es válido", userName, idRolActivo);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ResponseModel.error("No se encontraron unidades educativas o el rol no es válido", HttpStatus.NOT_FOUND.value()));
        }

        return ResponseEntity.ok(ResponseModel.exito("Lista de unidades educativas obtenida exitosamente", persona));
    }

    /**
     * Obtiene la lista paginada de estudiantes de un paralelo específico
     *
     * @param codigoRue  Código RUE de la unidad educativa
     * @param idParalelo ID del paralelo A,B,C.., etc
     * @param limite     Número máximo de registros por página (por defecto: 10,
     *                   máximo: 100)
     * @param pagina     Número de página (por defecto: 1)
     * @param busqueda   Término de búsqueda opcional
     * @return ResponseEntity con la lista de estudiantes
     */
    @GetMapping("/{codigoRue}/paralelo/{idParalelo}")
    public ResponseEntity<ResponseModel<UnidadesEducativasResponse>> obtenerEstudiantesPorParalelo(
            @PathVariable int codigoRue,
            @PathVariable String idParalelo,
            @RequestParam(name = "limite", defaultValue = "10") Integer limite,
            @RequestParam(name = "pagina", defaultValue = "1") Integer pagina,
            @RequestParam(name = "busqueda", defaultValue = "") String busqueda,
            Authentication authentication) {
        PaginacionRequestDto paginacion = PaginacionRequestDto.crear(pagina, limite, busqueda);

        if (authentication == null || !authentication.isAuthenticated()) {
            log.warn("Intento de acceso sin autenticación para la consulta de estudiantes");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ResponseModel.error("No autenticado", HttpStatus.UNAUTHORIZED.value()));
        }

        String userName = authentication.getName();

        UnidadesEducativasResponse estudiantes = unidadesEducativasService.obtenerEstudiantesFormateadosFilter(
                userName,
                codigoRue,
                idParalelo,
                paginacion.getLimite(),
                paginacion.getPagina(),
                paginacion.getBusqueda());

        if (estudiantes == null) {
            log.warn("No se encontraron estudiantes para el paralelo: {}", idParalelo);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseModel.error("No se encontraron estudiantes para este paralelo",
                            HttpStatus.NOT_FOUND.value()));
        }

        return ResponseEntity.ok(
                ResponseModel.exito("Lista de estudiantes generada exitosamente", estudiantes));
    }

    /**
     * Obtiene la lista paginada de estudiantes de un paralelo específico
     *
     * @param codigoRue  Código RUE de la unidad educativa
     * @param idParalelo ID del paralelo A,B,C.., etc
     *
     * @return ResponseEntity url de archivo pdf
     */
    @GetMapping("/declaraciones-juradas/documento-descargar")
    public ResponseEntity<ResponseModel<UnidadesEducativasDescargarDeclaracionJuaradaResponse>> descargarDeclaracionesJuradas(
            @RequestParam(defaultValue = "0") int rue,
            @RequestParam(defaultValue = "") String paralelo,
            @RequestParam(defaultValue = "") String rude) {
        ResponseModel<UnidadesEducativasDescargarDeclaracionJuaradaResponse> declaracionJurada = unidadesEducativasService
                .obtenerEstudiantesPorParalelo(
                        rue,
                        paralelo,
                        rude);

        if (!declaracionJurada.isExitoso()) {
            int status = declaracionJurada.getEstado() != null ? declaracionJurada.getEstado()
                    : HttpStatus.INTERNAL_SERVER_ERROR.value();
            log.warn("No se pudieron generar las declaraciones juradas para el paralelo {}. Motivo: {}", paralelo,
                    declaracionJurada.getMensaje());
            return ResponseEntity.status(status).body(declaracionJurada);
        }

        return ResponseEntity.ok(declaracionJurada);
    }

    @GetMapping("/{codigoRue}/estadisticas")
    public ResponseEntity<ResponseModel<UnidadEducativaEstadisticaDto>> obtenerEstadisticas(
            @PathVariable int codigoRue) {
        UnidadEducativaEstadisticaDto estadisticas = unidadesEducativasService.obtenerEstadisticas(codigoRue);
        return ResponseEntity.ok(ResponseModel.exito("Estadisticas obtenidas exitosamente", estadisticas));
    }

    /**
     * Obtiene diagnóstico detallado de un paralelo
     */
    @GetMapping("/{codigoRue}/paralelo/{paralelo}/estado-derivacion")
    public ResponseEntity<ResponseModel<Map<String, Object>>> diagnosticarParalelo(
            @PathVariable int codigoRue,
            @PathVariable String paralelo) {

        Map<String, Object> diagnostico = tramiteParaleloService.diagnosticarParalelo(
                codigoRue, paralelo.trim());

        if ((Integer) diagnostico.get("totalEstudiantes") == 0) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(ResponseModel.exito("Completado", diagnostico));
    }

    @GetMapping("/{codigoRue}/estudiantes")
    public ResponseEntity<ResponseModel<UnidadEducativaEstudianteDto>> obtenerEstudiantes(
            @PathVariable int codigoRue) {
        UnidadEducativaEstudianteDto estudiantes = unidadesEducativasService.getEstudiantes(codigoRue);
        return ResponseEntity.ok(ResponseModel.exito("Estudiantes obtenidos exitosamente", estudiantes));
    }

    private String extraerRolActivo(HttpServletRequest request) {
        return Optional.ofNullable(request.getHeader(AUTHORIZATION_HEADER))
                .filter(header -> header.startsWith("Bearer "))
                .map(token -> token.substring(7))
                .map(jwt -> {
                    try {
                        Map<String, Object> claims = jwtService.extraeClaims(jwt);
                        return (String) claims.get("idRol");
                    } catch (Exception ex) {
                        log.warn("No se pudo extraer el rol activo del token: {}", ex.getMessage());
                        return null;
                    }
                })
                .orElse(null);
    }
}
