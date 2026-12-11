package com.pragma.plazoleta.users.domain.spi;

import com.pragma.plazoleta.users.domain.model.User;

public interface IUserPersistencePort {
    User saveUser(User user);
    boolean existsByEmail(String email);
}