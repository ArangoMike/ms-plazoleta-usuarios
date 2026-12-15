package com.pragma.plazoleta.users.domain.spi;

import com.pragma.plazoleta.users.domain.model.User;

@FunctionalInterface
public interface ITokenGeneratorPort {
    String generateToken(User user);
}