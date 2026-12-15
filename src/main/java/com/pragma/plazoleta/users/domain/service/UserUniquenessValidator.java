package com.pragma.plazoleta.users.domain.service;

import com.pragma.plazoleta.users.domain.exception.DocumentNumberAlreadyExistsException;
import com.pragma.plazoleta.users.domain.exception.EmailAlreadyExistsException;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;

public class UserUniquenessValidator {

    private final IUserPersistencePort userPersistencePort;

    public UserUniquenessValidator(IUserPersistencePort userPersistencePort) {
        this.userPersistencePort = userPersistencePort;
    }

    public void validate(User user) {
        if (userPersistencePort.existsByEmail(user.getEmail())) {
            throw new EmailAlreadyExistsException();
        }
        if (userPersistencePort.existsByDocumentNumber(user.getDocumentNumber())) {
            throw new DocumentNumberAlreadyExistsException();
        }
    }
}