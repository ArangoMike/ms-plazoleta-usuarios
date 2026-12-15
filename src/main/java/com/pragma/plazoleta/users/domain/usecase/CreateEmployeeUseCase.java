package com.pragma.plazoleta.users.domain.usecase;

import com.pragma.plazoleta.users.domain.api.ICreateEmployeeServicePort;
import com.pragma.plazoleta.users.domain.model.Role;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.domain.service.UserUniquenessValidator;
import com.pragma.plazoleta.users.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.users.domain.spi.IPasswordEncoderPort;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;

public class CreateEmployeeUseCase implements ICreateEmployeeServicePort {

    private final IUserPersistencePort userPersistencePort;
    private final IPasswordEncoderPort passwordEncoderPort;
    private final UserUniquenessValidator userUniquenessValidator;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public CreateEmployeeUseCase(IUserPersistencePort userPersistencePort,
                                 IPasswordEncoderPort passwordEncoderPort,
                                 UserUniquenessValidator userUniquenessValidator,
                                 IAuthenticatedUserPort authenticatedUserPort) {
        this.userPersistencePort = userPersistencePort;
        this.passwordEncoderPort = passwordEncoderPort;
        this.userUniquenessValidator = userUniquenessValidator;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    @Override
    public User createEmployee(User user) {
        userUniquenessValidator.validate(user);

        user.setId(null);
        user.setBirthDate(null);
        user.setRole(Role.EMPLOYEE);
        user.setCreatedBy(authenticatedUserPort.getCurrentUserId());
        user.setPassword(passwordEncoderPort.encode(user.getPassword()));

        return userPersistencePort.saveUser(user);
    }
}