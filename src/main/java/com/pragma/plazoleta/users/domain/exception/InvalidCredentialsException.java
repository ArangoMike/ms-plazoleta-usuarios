package com.pragma.plazoleta.users.domain.exception;

public class InvalidCredentialsException extends DomainException {
    public InvalidCredentialsException() {
        super("Correo o clave incorrectos");
    }
}