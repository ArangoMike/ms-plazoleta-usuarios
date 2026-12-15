package com.pragma.plazoleta.users.infrastructure.out.security;

import com.pragma.plazoleta.users.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.users.infrastructure.exception.UnauthenticatedUserException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public class JwtAuthenticatedUserAdapter implements IAuthenticatedUserPort {

    @Override
    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            throw new UnauthenticatedUserException();
        }
        String subject = jwtAuthentication.getToken().getSubject();
        if (subject == null) {
            throw new UnauthenticatedUserException();
        }
        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException ex) {
            throw new UnauthenticatedUserException();
        }
    }
}