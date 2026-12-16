package com.pragma.plazoleta.users.domain.usecase;

import com.pragma.plazoleta.users.domain.api.ICreateCustomerServicePort;
import com.pragma.plazoleta.users.domain.model.Role;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.domain.service.UserUniquenessValidator;
import com.pragma.plazoleta.users.domain.spi.IPasswordEncoderPort;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;

public class CreateCustomerUseCase implements ICreateCustomerServicePort {

    private final IUserPersistencePort userPersistencePort;
    private final IPasswordEncoderPort passwordEncoderPort;
    private final UserUniquenessValidator userUniquenessValidator;

    public CreateCustomerUseCase(IUserPersistencePort userPersistencePort,
                                 IPasswordEncoderPort passwordEncoderPort,
                                 UserUniquenessValidator userUniquenessValidator) {
        this.userPersistencePort = userPersistencePort;
        this.passwordEncoderPort = passwordEncoderPort;
        this.userUniquenessValidator = userUniquenessValidator;
    }

    @Override
    public User createCustomer(User user) {
        userUniquenessValidator.validate(user);

        user.setId(null);
        user.setBirthDate(null);
        user.setCreatedBy(null);
        user.setRole(Role.CUSTOMER);
        user.setPassword(passwordEncoderPort.encode(user.getPassword()));

        return userPersistencePort.saveUser(user);
    }
}