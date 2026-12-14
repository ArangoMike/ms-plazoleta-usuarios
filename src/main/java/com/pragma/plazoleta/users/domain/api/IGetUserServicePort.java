package com.pragma.plazoleta.users.domain.api;

import com.pragma.plazoleta.users.domain.model.User;

public interface IGetUserServicePort {
    User getUserById(Long id);
}