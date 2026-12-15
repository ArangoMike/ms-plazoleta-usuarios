package com.pragma.plazoleta.users.domain.usecase;

import com.pragma.plazoleta.users.domain.api.ILoginServicePort;
import com.pragma.plazoleta.users.domain.exception.InvalidCredentialsException;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.domain.spi.IPasswordEncoderPort;
import com.pragma.plazoleta.users.domain.spi.ITokenGeneratorPort;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;

public class LoginUseCase implements ILoginServicePort {

    private final IUserPersistencePort userPersistencePort;
    private final IPasswordEncoderPort passwordEncoderPort;
    private final ITokenGeneratorPort tokenGeneratorPort;

    public LoginUseCase(IUserPersistencePort userPersistencePort,
                        IPasswordEncoderPort passwordEncoderPort,
                        ITokenGeneratorPort tokenGeneratorPort) {
        this.userPersistencePort = userPersistencePort;
        this.passwordEncoderPort = passwordEncoderPort;
        this.tokenGeneratorPort = tokenGeneratorPort;
    }

    @Override
    public String login(String email, String rawPassword) {
        User user = userPersistencePort.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoderPort.matches(rawPassword, user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return tokenGeneratorPort.generateToken(user);
    }
}