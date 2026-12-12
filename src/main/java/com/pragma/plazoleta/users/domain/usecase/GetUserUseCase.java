package com.pragma.plazoleta.users.domain.usecase;

import com.pragma.plazoleta.users.domain.api.IGetUserServicePort;
import com.pragma.plazoleta.users.domain.exception.UserNotFoundException;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;


public class GetUserUseCase implements IGetUserServicePort {

    private final IUserPersistencePort userPersistencePort;

    public GetUserUseCase(IUserPersistencePort userPersistencePort) {
        this.userPersistencePort = userPersistencePort;
    }

    @Override
    public User getUserById(Long id) {
        return userPersistencePort.findById(id)
                .orElseThrow(UserNotFoundException::new);
    }
}