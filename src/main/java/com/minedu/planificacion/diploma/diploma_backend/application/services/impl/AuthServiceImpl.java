package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.AuthDataDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.AuthResponseDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.CambioRolRequestDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ParaleloTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.PermisoModuloTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.PersonaTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.PropiedadesModuloDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.RoleTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.SubModuloTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.AuthService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.ModuloService;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.PersonaEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.RolEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.UsuarioEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.UsuarioRolEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.SoftkeyTokenRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UsuarioRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.security.TokenJwtConfig;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@Service
public class AuthServiceImpl implements AuthService {

        private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

        @Autowired
        private SoftkeyTokenRepository softkeyTokenRepository;

        @Autowired
        private ModuloService moduloService;

        @Autowired
        private UsuarioRepository usuarioRepository;

        @Override
        @Transactional(readOnly = true)
        public AuthResponseDto cambiarRol(String username, CambioRolRequestDto cambioRolRequest) {

                logger.info("Cambio Rol en la misma sesion - usuario: " + username);
                logger.info("Cambio Rol en la misma sesion - rol: " + cambioRolRequest.getIdRol());
                logger.info("Cambio Rol en la misma sesion - rol: " + cambioRolRequest.getRol());

                UsuarioEntity usuario = usuarioRepository.findByUsuario(username)
                                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

                Long nuevoRolId = cambioRolRequest.getIdRol();

                // Verificar que el usuario tiene el rol al que intenta cambiar
                UsuarioRolEntity rolActivo = usuario.getUsuarioRoles().stream()
                                .filter(ur -> ur.getRol().getId().equals(nuevoRolId))
                                .findFirst()
                                .orElseThrow(() -> new RuntimeException(
                                                "El usuario no tiene asignado el rol con ID: " + nuevoRolId));

                // Obtener todas las autoridades del usuario
                List<GrantedAuthority> authorities = usuario.getUsuarioRoles().stream()
                                .map(UsuarioRolEntity::getRol)
                                .map(rol -> new SimpleGrantedAuthority(rol.getRol()))
                                .collect(Collectors.toList());

                // Generar el nuevo token con el rol actualizado
                String nuevoToken = generarToken(usuario, rolActivo.getRol(), authorities);

                // Construye LoginResponseDto
                List<RoleTypeDto> rolesDto = new ArrayList<>();
                if (usuario.getUsuarioRoles() != null) {
                        for (UsuarioRolEntity usuarioRol : usuario.getUsuarioRoles()) {
                                if (usuarioRol.getRol() != null) {
                                        List<PermisoModuloTypeDto> modulos = moduloService
                                                        .obtenerModulosSubmodulos(usuarioRol.getRol().getRol());

                                        // Si el rol es 9 ('DIR') - add paralelos como submódulos.
                                        if (rolActivo != null && rolActivo.getRol() != null
                                                        && "9".equals(rolActivo.getRol().getId().toString())) {
                                                ArrayList<String> cod_sie_ue = moduloService
                                                                .obtenerUEDirector(usuario.getId().intValue());
                                                if (cod_sie_ue != null && !cod_sie_ue.isEmpty()) {
                                                        // (primer colegio por defecto)
                                                        List<ParaleloTypeDto> paralelos = moduloService
                                                                        .obtenerParalelosDirector(
                                                                                        usuario.getId().intValue(),
                                                                                        Integer.parseInt(cod_sie_ue
                                                                                                        .get(0)));
                                                        List<SubModuloTypeDto> subModulosParalelos = paralelos.stream()
                                                                        .map(paralelo -> {
                                                                                PropiedadesModuloDto props = new PropiedadesModuloDto();
                                                                                props.setDescripcion(
                                                                                                "Estudiantes del Paralelo "
                                                                                                                + paralelo.getParalelo());
                                                                                props.setIcono("assignment_ind");
                                                                                return new SubModuloTypeDto(
                                                                                                Long.valueOf(paralelo
                                                                                                                .getId()),
                                                                                                "ACTIVO",
                                                                                                "Paralelo " + paralelo
                                                                                                                .getParalelo(),
                                                                                                "/director-ue/paralelos/"
                                                                                                                + paralelo.getParalelo(),
                                                                                                "Paralelo " + paralelo
                                                                                                                .getParalelo(),
                                                                                                props);
                                                                        }).collect(Collectors.toList());
                                                        modulos.stream().filter(module -> "Unidad Educativa"
                                                                        .equals(module.getLabel()))
                                                                        .findFirst()
                                                                        .ifPresent(moduloUE -> moduloUE.getSubModulo()
                                                                                        .addAll(subModulosParalelos));
                                                }
                                        }

                                        RoleTypeDto roleDto = RoleTypeDto.builder()
                                                        .idRol(usuarioRol.getRol().getId().toString())
                                                        .rol(usuarioRol.getRol().getRol())
                                                        .nombre(usuarioRol.getRol().getNombre())
                                                        .descripcion(usuarioRol.getRol().getDescripcion())
                                                        .modulos(modulos) // permisos
                                                        .build();
                                        rolesDto.add(roleDto);
                                }
                        }
                }

                PersonaEntity persona = usuario.getPersona();
                PersonaTypeDto personaDto = new PersonaTypeDto();
                if (persona != null) {
                        personaDto.setNombres(persona.getNombres());
                        personaDto.setPrimerApellido(persona.getPrimerApellido());
                        personaDto.setSegundoApellido(persona.getSegundoApellido());
                        personaDto.setTipoDocumento(persona.getTipoDocumento());
                        personaDto.setNroDocumento(persona.getNroDocumento());
                }

                AuthDataDto authData = AuthDataDto.builder()
                                .access_token(nuevoToken)
                                .id(usuario.getId().toString())
                                .usuario(usuario.getUsuario())
                                .ciudadaniaDigital(false)
                                .correoElectronico(usuario.getCorreoElectronico())
                                .idDepartamento(usuario.getPersona().getIdDepartamento())
                                .idDistrito(usuario.getPersona().getIdDistrito())
                                .urlFoto(null)
                                .estado(usuario.getEstado().toString())
                                .tieneFirmaDigital(!softkeyTokenRepository.findByUsername(username).isEmpty())
                                .roles(rolesDto)
                                .idRol(rolActivo != null && rolActivo.getRol() != null
                                                ? rolActivo.getRol().getId().toString()
                                                : null)
                                .rol(rolActivo != null && rolActivo.getRol() != null ? rolActivo.getRol().getRol()
                                                : null)
                                .persona(personaDto)
                                .build();

                return AuthResponseDto.builder()
                                .finalizado(true)
                                .mensaje("Rol cambiado exitosamente.")
                                .datos(authData)
                                .build();
        }

        private String generarToken(UsuarioEntity usuario, RolEntity rolActivo, List<GrantedAuthority> authorities) {
                try {
                        List<String> roles = authorities.stream().map(GrantedAuthority::getAuthority)
                                        .collect(Collectors.toList());
                        Claims claims = Jwts.claims()
                                        .add("id", usuario.getId().toString())
                                        .add("roles", roles)
                                        .add("idRol", rolActivo.getId().toString())
                                        .add("rol", rolActivo.getRol())
                                        .build();

                        return Jwts.builder()
                                        .header().add("typ", "JWT").and()
                                        .claims(claims)
                                        .subject(usuario.getUsuario())
                                        .signWith(TokenJwtConfig.SECRET_KEY)
                                        .issuedAt(new Date())
                                        .expiration(new Date(System.currentTimeMillis() + 3600000)) // 1 hora
                                        .compact();
                } catch (Exception e) {
                        throw new RuntimeException("Error al generar el token JWT", e);
                }
        }
}
