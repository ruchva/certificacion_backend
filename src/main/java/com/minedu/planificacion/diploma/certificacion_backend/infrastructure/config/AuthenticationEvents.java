package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.config;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.UsuarioEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.UsuarioRepository;

@Component
public class AuthenticationEvents {

    private static final int MAX_ATTEMPTS = 5;
    private static final int LOCK_TIME_MINUTES = 15;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        String username = (String) event.getAuthentication().getPrincipal();
        Optional<UsuarioEntity> usuarioOptional = usuarioRepository.findByUsuarioSimple(username);

        if (usuarioOptional.isPresent()) {
            UsuarioEntity usuario = usuarioOptional.get();
            int intentos = (usuario.getIntentos() == null) ? 1 : usuario.getIntentos() + 1;

            Timestamp fechaBloqueo = null;
            if (intentos >= MAX_ATTEMPTS) {
                fechaBloqueo = Timestamp.from(Instant.now().plus(LOCK_TIME_MINUTES, ChronoUnit.MINUTES));
            }

            usuarioRepository.updateIntentosAndBloqueo(username, intentos, fechaBloqueo);
        }
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        String username = event.getAuthentication().getName();
        Optional<UsuarioEntity> usuarioOptional = usuarioRepository.findByUsuarioSimple(username);

        if (usuarioOptional.isPresent()) {
            UsuarioEntity usuario = usuarioOptional.get();
            if (usuario.getIntentos() != null && usuario.getIntentos() > 0) {
                usuarioRepository.resetIntentos(username);
            }
        }
    }
}
