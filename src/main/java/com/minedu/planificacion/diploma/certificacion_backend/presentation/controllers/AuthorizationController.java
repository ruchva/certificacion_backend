package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.AuthResponseDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.ModuloPadreDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.ModulosTodosTypeDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.PoliticasTypeDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.PropiedadesModuloDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.RolTodosTypeDto;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.CasbinRuleEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.EstadoEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.ModuloEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.RolEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.CasbinRuleRepository;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.ModuloRepository;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.RolRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/autorizacion")
@RequiredArgsConstructor
public class AuthorizationController {

        private static final String MENSAJE_REGISTROS_OBTENIDOS_CON_EXITO = "Registros obtenidos con éxito.";
        private static final String MENSAJE_POLITICAS_OBTENIDAS_CON_EXITO = "Políticas obtenidas con éxito.";
        private static final String MENSAJE_POLITICA_CREADA_CON_EXITO = "Política creada con éxito.";
        private static final String MENSAJE_POLITICA_ACTUALIZADA_CON_EXITO = "Política actualizada con éxito.";
        private static final String MENSAJE_POLITICA_ELIMINADA_CON_EXITO = "Política eliminada con éxito.";
        private static final String MENSAJE_MODULO_CREADO_CON_EXITO = "Módulo creado con éxito.";
        private static final String MENSAJE_MODULO_ACTUALIZADO_CON_EXITO = "Módulo actualizado con éxito.";
        private static final String MENSAJE_MODULO_ELIMINADO_CON_EXITO = "Módulo eliminado con éxito.";
        private static final String MENSAJE_ROL_CREADO_CON_EXITO = "Rol creado con éxito.";
        private static final String MENSAJE_ROL_ACTUALIZADO_CON_EXITO = "Rol actualizado con éxito.";
        private static final String MENSAJE_ROL_NO_EXISTE = "El rol no existe.";
        private static final String MENSAJE_POLITICA_A_ACTUALIZAR_NO_EXISTE = "La política a actualizar no existe.";
        private static final String MENSAJE_ROL_A_ACTUALIZAR_NO_EXISTE = "El rol a actualizar no existe.";
        private static final String MENSAJE_POLITICA_A_ELIMINAR_NO_EXISTE = "La política a eliminar no existe.";
        private static final String MENSAJE_MODULO_PADRE_NO_EXISTE = "El módulo padre no existe.";
        private static final String MENSAJE_MODULO_A_ELIMINAR_NO_EXISTE = "El módulo a eliminar no existe.";
        private static final String MENSAJE_MODULO_A_ACTUALIZAR_NO_EXISTE = "El módulo a actualizar no existe.";
        private static final String MENSAJE_MODULO_NO_EXISTE = "El módulo no existe.";
        /*
         * - GET /api/autorizacion/permisos
         * - GET /api/autorizacion/politicas
         * - POST /api/autorizacion/politicas
         * - PATCH /api/autorizacion/politicas
         * - DELETE /api/autorizacion/politicas
         * - GET /api/autorizacion/modulos
         * - POST /api/autorizacion/modulos
         * - DELETE /api/autorizacion/modulos
         * - PATCH /api/autorizacion/modulos/:id
         * - PATCH /api/autorizacion/modulos/:id/activacion
         * - PATCH /api/autorizacion/modulos/:id/inactivacion
         * - GET /api/autorizacion/roles
         * - POST /api/autorizacion/roles
         * - GET /api/autorizacion/roles/todos
         * - PATCH /api/autorizacion/roles/:id
         * - PATCH /api/autorizacion/roles/:id/activacion
         * - PATCH /api/autorizacion/roles/:id/inactivacion
         */

        private final CasbinRuleRepository casbinRuleRepository;
        private final RolRepository rolRepository;
        private final ModuloRepository moduloRepository;

        @GetMapping("/permisos")
        @PreAuthorize("isAuthenticated()")
        public AuthResponseDto getPermisos() {
                List<CasbinRuleEntity> rules = casbinRuleRepository.findByV3("frontend");
                List<List<String>> permisos = rules.stream()
                                .map(rule -> Arrays.asList(rule.getV0(), rule.getV1(), rule.getV2(), rule.getV3()))
                                .collect(Collectors.toList());

                return AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MENSAJE_REGISTROS_OBTENIDOS_CON_EXITO)
                                .datos(permisos)
                                .build();
        }

        @GetMapping("/politicas")
        @PreAuthorize("isAuthenticated()")
        public AuthResponseDto getPoliticas() {
                List<CasbinRuleEntity> rules = casbinRuleRepository.findByV3("frontend");
                List<PoliticasTypeDto> politicas = rules.stream()
                                .map(rule -> PoliticasTypeDto.builder()
                                                .sujeto(rule.getV0())
                                                .objeto(rule.getV1())
                                                .accion(rule.getV2())
                                                .app(rule.getV3())
                                                .build())
                                .collect(Collectors.toList());
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("total", politicas.size());
                responseData.put("filas", politicas);

                return AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MENSAJE_POLITICAS_OBTENIDAS_CON_EXITO)
                                .datos(responseData)
                                .build();
        }

        @PostMapping("/politicas")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<AuthResponseDto> crearPolitica(@RequestBody CasbinRuleEntity nuevaRegla) {
                CasbinRuleEntity savedRule = casbinRuleRepository.save(nuevaRegla);

                AuthResponseDto response = AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MENSAJE_POLITICA_CREADA_CON_EXITO)
                                .datos(savedRule)
                                .build();

                return new ResponseEntity<>(response, HttpStatus.CREATED);
        }

        @PatchMapping("/politicas")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<AuthResponseDto> actualizarPolitica(@RequestBody CasbinRuleEntity reglaActualizada) {
                if (reglaActualizada.getId() == null || !casbinRuleRepository.existsById(reglaActualizada.getId())) {
                        return new ResponseEntity<>(AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MENSAJE_POLITICA_A_ACTUALIZAR_NO_EXISTE)
                                        .build(), HttpStatus.NOT_FOUND);
                }

                CasbinRuleEntity updatedRule = casbinRuleRepository.save(reglaActualizada);

                AuthResponseDto response = AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MENSAJE_POLITICA_ACTUALIZADA_CON_EXITO)
                                .datos(updatedRule)
                                .build();

                return new ResponseEntity<>(response, HttpStatus.OK);
        }

        @DeleteMapping("/politicas/{id}")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<AuthResponseDto> eliminarPolitica(@PathVariable Long id) {
                if (!casbinRuleRepository.existsById(id)) {
                        return new ResponseEntity<>(AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MENSAJE_POLITICA_A_ELIMINAR_NO_EXISTE)
                                        .build(), HttpStatus.NOT_FOUND);
                }

                casbinRuleRepository.deleteById(id);

                AuthResponseDto response = AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MENSAJE_POLITICA_ELIMINADA_CON_EXITO)
                                .build();

                return new ResponseEntity<>(response, HttpStatus.OK);
        }

        @GetMapping("/modulos")
        @PreAuthorize("isAuthenticated()")
        public AuthResponseDto getModulos() {
                List<ModuloEntity> modulos = moduloRepository.findAll();
                final ObjectMapper objectMapper = new ObjectMapper();
                List<ModulosTodosTypeDto> modulosDtos = modulos.stream()
                                .map(modulo -> {
                                        PropiedadesModuloDto propiedadesDto = null;
                                        try {
                                                String jsonString = modulo.getPropiedades();
                                                if (jsonString != null && !jsonString.isEmpty()) {
                                                        propiedadesDto = objectMapper.readValue(jsonString,
                                                                        PropiedadesModuloDto.class);
                                                }
                                        } catch (JsonProcessingException e) {
                                                // log producción
                                                System.err.println(
                                                                "Error al deserializar propiedades del módulo con ID "
                                                                                + modulo.getId());
                                                e.printStackTrace();
                                        }
                                        return ModulosTodosTypeDto.builder()
                                                        .estado(modulo.getEstado().toString())
                                                        .fechaCreacion(modulo.get_fecha_creacion())
                                                        .id(modulo.getId().toString())
                                                        .label(modulo.getLabel())
                                                        .url(modulo.getUrl())
                                                        .nombre(modulo.getNombre())
                                                        .propiedades(propiedadesDto)
                                                        .modulo(modulo.getModulo() != null
                                                                        ? new ModuloPadreDto(modulo.getModulo().getId()
                                                                                        .toString())
                                                                        : null)
                                                        .build();
                                })
                                .collect(Collectors.toList());
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("total", modulosDtos.size());
                responseData.put("filas", modulosDtos);

                return AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MENSAJE_REGISTROS_OBTENIDOS_CON_EXITO)
                                .datos(responseData)
                                .build();
        }

        @PostMapping("/modulos")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<AuthResponseDto> crearModulo(@RequestBody ModuloEntity nuevoModulo) {
                if (nuevoModulo.getModulo() != null && nuevoModulo.getModulo().getId() != null) {
                        Optional<ModuloEntity> moduloPadre = moduloRepository.findById(nuevoModulo.getModulo().getId());
                        if (moduloPadre.isPresent()) {
                                nuevoModulo.setModulo(moduloPadre.get());
                        } else {
                                return new ResponseEntity<>(AuthResponseDto.builder()
                                                .finalizado(false)
                                                .mensaje(MENSAJE_MODULO_PADRE_NO_EXISTE)
                                                .build(), HttpStatus.BAD_REQUEST);
                        }
                }

                ModuloEntity savedModulo = moduloRepository.save(nuevoModulo);

                AuthResponseDto response = AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MENSAJE_MODULO_CREADO_CON_EXITO)
                                .datos(savedModulo)
                                .build();

                return new ResponseEntity<>(response, HttpStatus.CREATED);
        }

        @DeleteMapping("/modulos/{id}")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<AuthResponseDto> eliminarModulo(@PathVariable Long id) {
                if (!moduloRepository.existsById(id)) {
                        return new ResponseEntity<>(AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MENSAJE_MODULO_A_ELIMINAR_NO_EXISTE)
                                        .build(), HttpStatus.NOT_FOUND);
                }

                moduloRepository.deleteById(id);

                AuthResponseDto response = AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MENSAJE_MODULO_ELIMINADO_CON_EXITO)
                                .build();

                return new ResponseEntity<>(response, HttpStatus.OK);
        }

        @PatchMapping("/modulos/{id}")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<AuthResponseDto> actualizarModulo(@PathVariable Long id,
                        @RequestBody ModuloEntity moduloActualizado) {
                Optional<ModuloEntity> moduloExistente = moduloRepository.findById(id);
                if (moduloExistente.isEmpty()) {
                        return new ResponseEntity<>(AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MENSAJE_MODULO_A_ACTUALIZAR_NO_EXISTE)
                                        .build(), HttpStatus.NOT_FOUND);
                }

                // Mapea los campos del objeto de la solicitud al objeto existente
                ModuloEntity moduloToUpdate = moduloExistente.get();
                // Mapeo de campos, se puede usar BeanUtils.copyProperties() o setters
                if (moduloActualizado.getLabel() != null)
                        moduloToUpdate.setLabel(moduloActualizado.getLabel());
                if (moduloActualizado.getUrl() != null)
                        moduloToUpdate.setUrl(moduloActualizado.getUrl());
                if (moduloActualizado.getNombre() != null)
                        moduloToUpdate.setNombre(moduloActualizado.getNombre());
                // PROPIEDADES verificar como se modifica en Nest

                // Si el módulo padre se actualiza
                if (moduloActualizado.getModulo() != null && moduloActualizado.getModulo().getId() != null) {
                        Optional<ModuloEntity> moduloPadre = moduloRepository
                                        .findById(moduloActualizado.getModulo().getId());
                        if (moduloPadre.isPresent()) {
                                moduloToUpdate.setModulo(moduloPadre.get());
                        } else {
                                return new ResponseEntity<>(AuthResponseDto.builder()
                                                .finalizado(false)
                                                .mensaje(MENSAJE_MODULO_PADRE_NO_EXISTE)
                                                .build(), HttpStatus.BAD_REQUEST);
                        }
                }

                ModuloEntity updatedModulo = moduloRepository.save(moduloToUpdate);

                AuthResponseDto response = AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MENSAJE_MODULO_ACTUALIZADO_CON_EXITO)
                                .datos(updatedModulo)
                                .build();

                return new ResponseEntity<>(response, HttpStatus.OK);
        }

        @PatchMapping("/modulos/{id}/activacion")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<AuthResponseDto> activarModulo(@PathVariable Long id) {
                return cambiarEstadoModulo(id, EstadoEntity.ACTIVO);
        }

        @PatchMapping("/modulos/{id}/inactivacion")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<AuthResponseDto> inactivarModulo(@PathVariable Long id) {
                return cambiarEstadoModulo(id, EstadoEntity.INACTIVO);
        }

        private ResponseEntity<AuthResponseDto> cambiarEstadoModulo(Long id, EstadoEntity nuevoEstado) {
                Optional<ModuloEntity> moduloOptional = moduloRepository.findById(id);

                if (moduloOptional.isEmpty()) {
                        return new ResponseEntity<>(AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MENSAJE_MODULO_NO_EXISTE)
                                        .build(), HttpStatus.NOT_FOUND);
                }

                ModuloEntity modulo = moduloOptional.get();
                modulo.setEstado(nuevoEstado);
                ModuloEntity updatedModulo = moduloRepository.save(modulo);

                String mensaje = String.format("Módulo %s con éxito.",
                                nuevoEstado == EstadoEntity.ACTIVO ? "activado" : "inactivado");

                AuthResponseDto response = AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(mensaje)
                                .datos(updatedModulo)
                                .build();

                return new ResponseEntity<>(response, HttpStatus.OK);
        }

        @GetMapping("/roles")
        @PreAuthorize("isAuthenticated()")
        public AuthResponseDto getRoles() {
                List<RolEntity> roles = rolRepository.findAll();
                List<RolTodosTypeDto> rolesDtos = roles.stream()
                                .map(rol -> RolTodosTypeDto.builder()
                                                .estado(rol.getEstado().toString())
                                                .id(rol.getId().toString())
                                                .rol(rol.getRol())
                                                .nombre(rol.getNombre())
                                                .descripcion(rol.getDescripcion())
                                                .build())
                                .collect(Collectors.toList());

                return AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MENSAJE_REGISTROS_OBTENIDOS_CON_EXITO)
                                .datos(rolesDtos)
                                .build();
        }

        @PostMapping("/roles")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<AuthResponseDto> crearRol(@RequestBody RolEntity nuevoRol) {
                RolEntity savedRol = rolRepository.save(nuevoRol);

                AuthResponseDto response = AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MENSAJE_ROL_CREADO_CON_EXITO)
                                .datos(savedRol)
                                .build();

                return new ResponseEntity<>(response, HttpStatus.CREATED);
        }

        @GetMapping("/roles/todos")
        @PreAuthorize("isAuthenticated()")
        public AuthResponseDto getRolesTodos() {
                List<RolEntity> roles = rolRepository.findAll();
                List<RolTodosTypeDto> rolesDtos = roles.stream()
                                .map(rol -> RolTodosTypeDto.builder()
                                                .id(rol.getId().toString())
                                                .rol(rol.getRol())
                                                .nombre(rol.getNombre())
                                                .descripcion(rol.getDescripcion())
                                                .estado(rol.getEstado().toString())
                                                .fechaCreacion(rol.get_fecha_creacion())
                                                .build())
                                .collect(Collectors.toList());

                Map<String, Object> responseData = new HashMap<>();
                responseData.put("total", rolesDtos.size());
                responseData.put("filas", rolesDtos);

                return AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MENSAJE_REGISTROS_OBTENIDOS_CON_EXITO)
                                .datos(responseData)
                                .build();
        }

        @PatchMapping("/roles/{id}")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<AuthResponseDto> actualizarRol(@PathVariable Long id,
                        @RequestBody RolEntity rolActualizado) {
                Optional<RolEntity> rolExistente = rolRepository.findById(id);
                if (rolExistente.isEmpty()) {
                        return new ResponseEntity<>(AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MENSAJE_ROL_A_ACTUALIZAR_NO_EXISTE)
                                        .build(), HttpStatus.NOT_FOUND);
                }

                RolEntity rolToUpdate = rolExistente.get();
                // Mapea los campos del objeto de la solicitud al objeto existente
                if (rolActualizado.getRol() != null)
                        rolToUpdate.setRol(rolActualizado.getRol());
                if (rolActualizado.getNombre() != null)
                        rolToUpdate.setNombre(rolActualizado.getNombre());
                if (rolActualizado.getDescripcion() != null)
                        rolToUpdate.setDescripcion(rolActualizado.getDescripcion());

                RolEntity updatedRol = rolRepository.save(rolToUpdate);

                AuthResponseDto response = AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MENSAJE_ROL_ACTUALIZADO_CON_EXITO)
                                .datos(updatedRol)
                                .build();

                return new ResponseEntity<>(response, HttpStatus.OK);
        }

        @PatchMapping("/roles/{id}/activacion")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<AuthResponseDto> activarRol(@PathVariable Long id) {
                return cambiarEstadoRol(id, EstadoEntity.ACTIVO);
        }

        @PatchMapping("/roles/{id}/inactivacion")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<AuthResponseDto> inactivarRol(@PathVariable Long id) {
                return cambiarEstadoRol(id, EstadoEntity.INACTIVO);
        }

        private ResponseEntity<AuthResponseDto> cambiarEstadoRol(Long id, EstadoEntity nuevoEstado) {
                Optional<RolEntity> rolOptional = rolRepository.findById(id);

                if (rolOptional.isEmpty()) {
                        return new ResponseEntity<>(AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MENSAJE_ROL_NO_EXISTE)
                                        .build(), HttpStatus.NOT_FOUND);
                }

                RolEntity rol = rolOptional.get();
                rol.setEstado(nuevoEstado);
                RolEntity updatedRol = rolRepository.save(rol);

                String mensaje = String.format("Rol %s con éxito.",
                                nuevoEstado == EstadoEntity.ACTIVO ? "activado" : "inactivado");

                AuthResponseDto response = AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(mensaje)
                                .datos(updatedRol)
                                .build();

                return new ResponseEntity<>(response, HttpStatus.OK);
        }
}
