package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minedu.planificacion.diploma.certificacion_backend.application.dto.AuthResponseDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.ParametroTypeDto;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.EstadoEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.ParametroEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.ParametroRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/parametros")
@RequiredArgsConstructor
public class ParametrosController {
        private static final String MSG_NO_AUTORIZADO = "No autorizado";
        private static final String MSG_REGISTROS_EXITO = "Registros obtenidos con éxito.";
        private static final String MSG_PARAMETRO_NO_ENCONTRADO = "Parámetro no encontrado";
        private static final String MSG_PARAMETRO_ACTUALIZADO_EXITO = "Parámetro actualizado con éxito.";
        private static final String MSG_PARAMETRO_INACTIVADO_EXITO = "Parámetro inactivado con éxito.";

        // TODO: reutilizar si se necesitan parametros
        private final ParametroRepository parametroRepository;

        @GetMapping
        public AuthResponseDto getParametros(Authentication authentication) {

                if (authentication == null || !authentication.isAuthenticated()) {
                        return AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MSG_NO_AUTORIZADO)
                                        .build();
                }

                List<ParametroEntity> parametros = parametroRepository.findAll();
                List<ParametroTypeDto> parametroDtos = parametros.stream()
                                .map(parametro -> ParametroTypeDto.builder()
                                                .id(parametro.getId().toString())
                                                .codigo(parametro.getCodigo())
                                                .nombre(parametro.getNombre())
                                                .grupo(parametro.getGrupo())
                                                .descripcion(parametro.getDescripcion())
                                                .estado(parametro.getEstado().name())
                                                .build())
                                .toList();

                Map<String, Object> responseData = new HashMap<>();
                responseData.put("total", parametroDtos.size());
                responseData.put("filas", parametroDtos);

                return AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MSG_REGISTROS_EXITO)
                                .datos(responseData)
                                .build();
        }

        @PostMapping
        public AuthResponseDto postParametro(Authentication authentication,
                        @RequestBody ParametroTypeDto parametroDto) {

                if (authentication == null || !authentication.isAuthenticated()) {
                        return AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MSG_NO_AUTORIZADO)
                                        .build();
                }

                ParametroEntity nuevoParametro = new ParametroEntity();
                nuevoParametro.setCodigo(parametroDto.getCodigo());
                nuevoParametro.setNombre(parametroDto.getNombre());
                nuevoParametro.setGrupo(parametroDto.getGrupo());
                nuevoParametro.setDescripcion(parametroDto.getDescripcion());
                nuevoParametro.setEstado(EstadoEntity.ACTIVO);

                parametroRepository.save(nuevoParametro);

                return AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MSG_REGISTROS_EXITO)
                                .datos(nuevoParametro)
                                .build();
        }

        @GetMapping("/{grupo}/listado")
        public AuthResponseDto getGrupos(Authentication authentication, @PathVariable String grupo) {

                if (authentication == null || !authentication.isAuthenticated()) {
                        return AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MSG_NO_AUTORIZADO)
                                        .build();
                }

                List<String> grupos = parametroRepository.findGrupo(grupo);
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("total", grupos.size());
                responseData.put("filas", grupos);

                return AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MSG_REGISTROS_EXITO)
                                .datos(responseData)
                                .build();
        }

        @PatchMapping("/{id}")
        public AuthResponseDto patchParametro(Authentication authentication, @PathVariable Long id,
                        @RequestBody ParametroTypeDto parametroDto) {

                if (authentication == null || !authentication.isAuthenticated()) {
                        return AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MSG_NO_AUTORIZADO)
                                        .build();
                }

                @SuppressWarnings("null")
                Optional<ParametroEntity> optionalParametro = parametroRepository.findById(id);
                if (optionalParametro.isEmpty()) {
                        return AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MSG_PARAMETRO_NO_ENCONTRADO)
                                        .build();
                }

                ParametroEntity parametro = optionalParametro.get();
                parametro.setCodigo(parametroDto.getCodigo());
                parametro.setNombre(parametroDto.getNombre());
                parametro.setGrupo(parametroDto.getGrupo());
                parametro.setDescripcion(parametroDto.getDescripcion());
                parametro.setEstado(EstadoEntity.valueOf(parametroDto.getEstado()));

                parametroRepository.save(parametro);

                return AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MSG_PARAMETRO_ACTUALIZADO_EXITO)
                                .datos(parametro)
                                .build();
        }

        @PatchMapping("/{id}/activacion")
        public AuthResponseDto patchActivacionParametro(Authentication authentication, @PathVariable Long id) {

                if (authentication == null || !authentication.isAuthenticated()) {
                        return AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MSG_NO_AUTORIZADO)
                                        .build();
                }

                @SuppressWarnings("null")
                Optional<ParametroEntity> optionalParametro = parametroRepository.findById(id);
                if (optionalParametro.isEmpty()) {
                        return AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MSG_PARAMETRO_NO_ENCONTRADO)
                                        .build();
                }

                ParametroEntity parametro = optionalParametro.get();
                parametro.setEstado(parametro.getEstado() == EstadoEntity.ACTIVO ? EstadoEntity.INACTIVO
                                : EstadoEntity.ACTIVO);

                parametroRepository.save(parametro);

                return AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MSG_PARAMETRO_ACTUALIZADO_EXITO)
                                .datos(parametro)
                                .build();
        }

        @PatchMapping("/{id}/inactivacion")
        public AuthResponseDto patchInactivacionParametro(Authentication authentication, @PathVariable Long id) {

                if (authentication == null || !authentication.isAuthenticated()) {
                        return AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MSG_NO_AUTORIZADO)
                                        .build();
                }

                @SuppressWarnings("null")
                Optional<ParametroEntity> optionalParametro = parametroRepository.findById(id);
                if (optionalParametro.isEmpty()) {
                        return AuthResponseDto.builder()
                                        .finalizado(false)
                                        .mensaje(MSG_PARAMETRO_NO_ENCONTRADO)
                                        .build();
                }

                ParametroEntity parametro = optionalParametro.get();
                parametro.setEstado(EstadoEntity.INACTIVO);

                parametroRepository.save(parametro);

                return AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje(MSG_PARAMETRO_INACTIVADO_EXITO)
                                .datos(parametro)
                                .build();
        }
}
