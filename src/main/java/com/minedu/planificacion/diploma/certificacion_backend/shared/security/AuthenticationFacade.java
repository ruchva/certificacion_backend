package com.minedu.planificacion.diploma.certificacion_backend.shared.security;

import java.util.Collection;
import java.util.Optional;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Centraliza el acceso a la información del usuario autenticado para evitar
 * el acoplamiento directo con {@link SecurityContextHolder}.
 */
@Component
public class AuthenticationFacade {

    public Optional<Authentication> getAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return Optional.of(authentication);
    }

    public Optional<String> getCurrentRole() {
        return getAuthentication()
                .map(Authentication::getAuthorities)
                .map(authorities -> extractFirstAuthority(authorities).orElse(null));
    }

    public Optional<String> getCurrentRole(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return extractFirstAuthority(authentication.getAuthorities());
    }

    private Optional<String> extractFirstAuthority(Collection<? extends GrantedAuthority> authorities) {
        if (authorities == null || authorities.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(authorities.iterator().next().getAuthority());
    }
}
