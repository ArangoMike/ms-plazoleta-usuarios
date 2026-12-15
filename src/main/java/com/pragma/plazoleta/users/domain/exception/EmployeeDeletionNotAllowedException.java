package com.pragma.plazoleta.users.domain.exception;

public class EmployeeDeletionNotAllowedException extends DomainException {
    public EmployeeDeletionNotAllowedException() {
        super("Solo se puede eliminar un empleado creado por el propietario autenticado");
    }
}