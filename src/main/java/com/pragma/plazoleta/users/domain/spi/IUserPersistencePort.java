package com.pragma.plazoleta.users.domain.spi;

import com.pragma.plazoleta.users.domain.model.User;

import java.util.Optional;

public interface IUserPersistencePort {
    User saveUser(User user);
    boolean existsByEmail(String email);
    Optional<User> findById(Long id);
    Optional<User> findByEmail(String email);
}