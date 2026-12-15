package com.pragma.plazoleta.users.domain.usecase;

import com.pragma.plazoleta.users.domain.exception.InvalidCredentialsException;
import com.pragma.plazoleta.users.domain.model.Role;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.domain.spi.IPasswordEncoderPort;
import com.pragma.plazoleta.users.domain.spi.ITokenGeneratorPort;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {

    private static final String EMAIL = "ana@correo.com";
    private static final String RAW_PASSWORD = "secret123";
    private static final String HASHED_PASSWORD = "bcrypt-hash";

    @Mock
    private IUserPersistencePort userPersistencePort;
    @Mock
    private IPasswordEncoderPort passwordEncoderPort;
    @Mock
    private ITokenGeneratorPort tokenGeneratorPort;

    private LoginUseCase loginUseCase;

    @BeforeEach
    void setUp() {
        loginUseCase = new LoginUseCase(userPersistencePort, passwordEncoderPort, tokenGeneratorPort);
    }

    @Test
    void login_withValidCredentials_returnsGeneratedToken() {
        User user = owner();
        when(userPersistencePort.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoderPort.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(true);
        when(tokenGeneratorPort.generateToken(user)).thenReturn("jwt-token");

        String token = loginUseCase.login(EMAIL, RAW_PASSWORD);

        assertEquals("jwt-token", token);
    }

    @Test
    void login_whenEmailDoesNotExist_throwsInvalidCredentialsWithoutCheckingPassword() {
        when(userPersistencePort.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> loginUseCase.login(EMAIL, RAW_PASSWORD));

        verifyNoInteractions(passwordEncoderPort, tokenGeneratorPort);
    }

    @Test
    void login_whenPasswordDoesNotMatch_throwsInvalidCredentialsAndDoesNotGenerateToken() {
        when(userPersistencePort.findByEmail(EMAIL)).thenReturn(Optional.of(owner()));
        when(passwordEncoderPort.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> loginUseCase.login(EMAIL, RAW_PASSWORD));

        verify(tokenGeneratorPort, never()).generateToken(any());
    }

    private User owner() {
        return new User(7L, "Ana", "Pérez", "1020304050", "+573005698325",
                LocalDate.of(1995, 5, 20), EMAIL, HASHED_PASSWORD, Role.OWNER, null);
    }
}