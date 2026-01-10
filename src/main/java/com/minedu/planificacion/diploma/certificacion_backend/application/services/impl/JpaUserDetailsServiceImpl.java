package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.EstadoEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.UsuarioEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.UsuarioRolEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.UsuarioRepository;

@Service
public class JpaUserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Optional<UsuarioEntity> usuarioOptional = usuarioRepository.findByUsuario(username);
        if (usuarioOptional.isEmpty()) {
            throw new UsernameNotFoundException(String.format("Usuario '%s' no existe en el sistema!", username));
        }

        UsuarioEntity usuario = usuarioOptional.get();
        // si la cuenta está bloqueada
        if (usuario.getFechaBloqueo() != null && usuario.getFechaBloqueo().after(Timestamp.from(Instant.now()))) {
            throw new LockedException("La cuenta para el usuario " + username + " está bloqueada.");
        }

        // Obtener roles de forma segura
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (usuario.getUsuarioRoles() != null) {
            authorities = usuario.getUsuarioRoles().stream()
                    .filter(usuarioRol -> usuarioRol.getEstado() == EstadoEntity.ACTIVO)
                    .map(UsuarioRolEntity::getRol)
                    .filter(rol -> rol != null)
                    .map(rol -> new SimpleGrantedAuthority(rol.getRol()))
                    .collect(Collectors.toList());
        }

        return new User(
                usuario.getUsuario(),
                usuario.getContrasena(),
                true,
                true,
                true,
                true,
                authorities);
    }

}
