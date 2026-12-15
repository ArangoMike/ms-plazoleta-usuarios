package com.pragma.plazoleta.users.domain.exception;

public class DocumentNumberAlreadyExistsException extends DomainException {
    public DocumentNumberAlreadyExistsException() {
        super("Ya existe un usuario registrado con ese documento de identidad");
    }
}