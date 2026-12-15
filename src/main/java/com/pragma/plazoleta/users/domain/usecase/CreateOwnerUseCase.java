package com.pragma.plazoleta.users.domain.usecase;

import com.pragma.plazoleta.users.domain.api.ICreateOwnerServicePort;
import com.pragma.plazoleta.users.domain.exception.UnderageUserException;
import com.pragma.plazoleta.users.domain.model.Role;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.domain.service.UserUniquenessValidator;
import com.pragma.plazoleta.users.domain.spi.IPasswordEncoderPort;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;

public class CreateOwnerUseCase implements ICreateOwnerServicePort {

    private static final int MINIMUM_AGE = 18;

    private final IUserPersistencePort userPersistencePort;
    private final IPasswordEncoderPort passwordEncoderPort;
    private final UserUniquenessValidator userUniquenessValidator;
    private final Clock clock;

    public CreateOwnerUseCase(IUserPersistencePort userPersistencePort,
                              IPasswordEncoderPort passwordEncoderPort,
                              UserUniquenessValidator userUniquenessValidator,
                              Clock clock) {
        this.userPersistencePort = userPersistencePort;
        this.passwordEncoderPort = passwordEncoderPort;
        this.userUniquenessValidator = userUniquenessValidator;
        this.clock = clock;
    }

    @Override
    public User createOwner(User user) {
        validateIsAdult(user.getBirthDate());
        userUniquenessValidator.validate(user);

        user.setRole(Role.OWNER);
        user.setPassword(passwordEncoderPort.encode(user.getPassword()));

        return userPersistencePort.saveUser(user);
    }

    private void validateIsAdult(LocalDate birthDate) {
        int age = Period.between(birthDate, LocalDate.now(clock)).getYears();
        if (age < MINIMUM_AGE) {
            throw new UnderageUserException();
        }
    }
}