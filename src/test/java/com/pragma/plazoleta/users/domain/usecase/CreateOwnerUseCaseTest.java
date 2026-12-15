package com.pragma.plazoleta.users.domain.usecase;

import com.pragma.plazoleta.users.domain.exception.DocumentNumberAlreadyExistsException;
import com.pragma.plazoleta.users.domain.exception.EmailAlreadyExistsException;
import com.pragma.plazoleta.users.domain.exception.UnderageUserException;
import com.pragma.plazoleta.users.domain.model.Role;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.domain.service.UserUniquenessValidator;
import com.pragma.plazoleta.users.domain.spi.IPasswordEncoderPort;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateOwnerUseCaseTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneOffset.UTC);

    @Mock
    private IUserPersistencePort userPersistencePort;
    @Mock
    private IPasswordEncoderPort passwordEncoderPort;

    private CreateOwnerUseCase createOwnerUseCase;

    @BeforeEach
    void setUp() {
        createOwnerUseCase = new CreateOwnerUseCase(userPersistencePort, passwordEncoderPort,
                new UserUniquenessValidator(userPersistencePort), FIXED_CLOCK);
    }

    @Test
    void createOwner_withValidData_assignsOwnerRoleAndEncodesPassword() {
        User user = userBornOn(LocalDate.of(1995, 5, 20));
        when(userPersistencePort.existsByEmail(user.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(user.getDocumentNumber())).thenReturn(false);
        when(passwordEncoderPort.encode("secret123")).thenReturn("bcrypt-hash");
        when(userPersistencePort.saveUser(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = createOwnerUseCase.createOwner(user);

        assertEquals(Role.OWNER, result.getRole());
        assertEquals("bcrypt-hash", result.getPassword());
        verify(userPersistencePort).saveUser(user);
    }

    @Test
    void createOwner_turning18Today_isValid() {
        User user = userBornOn(LocalDate.of(2008, 12, 10));
        when(userPersistencePort.existsByEmail(any())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(any())).thenReturn(false);
        when(userPersistencePort.saveUser(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = createOwnerUseCase.createOwner(user);

        assertEquals(Role.OWNER, result.getRole());
    }

    @Test
    void createOwner_whenUnderage_throwsExceptionAndDoesNotTouchPersistence() {
        User user = userBornOn(LocalDate.of(2008, 12, 11));

        assertThrows(UnderageUserException.class, () -> createOwnerUseCase.createOwner(user));

        verifyNoInteractions(userPersistencePort, passwordEncoderPort);
    }

    @Test
    void createOwner_whenEmailAlreadyExists_throwsExceptionAndDoesNotSave() {
        User user = userBornOn(LocalDate.of(1995, 5, 20));
        when(userPersistencePort.existsByEmail(user.getEmail())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> createOwnerUseCase.createOwner(user));

        verify(userPersistencePort, never()).saveUser(any());
        verifyNoInteractions(passwordEncoderPort);
    }

    @Test
    void createOwner_whenDocumentNumberAlreadyExists_throwsExceptionAndDoesNotSave() {
        User user = userBornOn(LocalDate.of(1995, 5, 20));
        when(userPersistencePort.existsByEmail(user.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(user.getDocumentNumber())).thenReturn(true);

        assertThrows(DocumentNumberAlreadyExistsException.class, () -> createOwnerUseCase.createOwner(user));

        verify(userPersistencePort, never()).saveUser(any());
        verifyNoInteractions(passwordEncoderPort);
    }

    private User userBornOn(LocalDate birthDate) {
        return new User(null, "Ana", "Pérez", "1020304050", "+573005698325",
                birthDate, "ana@correo.com", "secret123", null, null);
    }
}