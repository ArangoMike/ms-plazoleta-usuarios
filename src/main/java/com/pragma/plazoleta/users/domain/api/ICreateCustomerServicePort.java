package com.pragma.plazoleta.users.domain.api;

import com.pragma.plazoleta.users.domain.model.User;

public interface ICreateCustomerServicePort {
    User createCustomer(User user);
}