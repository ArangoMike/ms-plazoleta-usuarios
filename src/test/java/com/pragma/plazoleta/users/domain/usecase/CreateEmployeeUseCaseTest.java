package com.pragma.plazoleta.users.domain.usecase;

import com.pragma.plazoleta.users.domain.exception.DocumentNumberAlreadyExistsException;
import com.pragma.plazoleta.users.domain.exception.EmailAlreadyExistsException;
import com.pragma.plazoleta.users.domain.model.Role;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.domain.service.UserUniquenessValidator;
import com.pragma.plazoleta.users.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.users.domain.spi.IPasswordEncoderPort;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateEmployeeUseCaseTest {

    private static final Long OWNER_ID = 2L;

    @Mock
    private IUserPersistencePort userPersistencePort;
    @Mock
    private IPasswordEncoderPort passwordEncoderPort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

    private CreateEmployeeUseCase createEmployeeUseCase;

    @BeforeEach
    void setUp() {
        createEmployeeUseCase = new CreateEmployeeUseCase(userPersistencePort, passwordEncoderPort,
                new UserUniquenessValidator(userPersistencePort), authenticatedUserPort);
    }

    @Test
    void createEmployee_withValidData_assignsEmployeeRoleCreatorAndEncodedPassword() {
        User user = newEmployee();
        user.setRole(Role.ADMIN);
        user.setBirthDate(LocalDate.of(1990, 1, 1));
        when(userPersistencePort.existsByEmail(user.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(user.getDocumentNumber())).thenReturn(false);
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);
        when(passwordEncoderPort.encode("secret123")).thenReturn("bcrypt-hash");
        when(userPersistencePort.saveUser(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = createEmployeeUseCase.createEmployee(user);

        assertEquals(Role.EMPLOYEE, result.getRole());
        assertEquals(OWNER_ID, result.getCreatedBy());
        assertEquals("bcrypt-hash", result.getPassword());
        assertNull(result.getBirthDate());
        verify(userPersistencePort).saveUser(user);
    }

    @Test
    void createEmployee_whenEmailAlreadyExists_throwsExceptionAndDoesNotSave() {
        User user = newEmployee();
        when(userPersistencePort.existsByEmail(user.getEmail())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> createEmployeeUseCase.createEmployee(user));

        verify(userPersistencePort, never()).saveUser(any());
        verifyNoInteractions(passwordEncoderPort, authenticatedUserPort);
    }

    @Test
    void createEmployee_whenDocumentNumberAlreadyExists_throwsExceptionAndDoesNotSave() {
        User user = newEmployee();
        when(userPersistencePort.existsByEmail(user.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(user.getDocumentNumber())).thenReturn(true);

        assertThrows(DocumentNumberAlreadyExistsException.class,
                () -> createEmployeeUseCase.createEmployee(user));

        verify(userPersistencePort, never()).saveUser(any());
        verifyNoInteractions(passwordEncoderPort, authenticatedUserPort);
    }

    private User newEmployee() {
        return new User(null, "Luis", "Gómez", "1122334455", "+573001112233",
                null, "luis@correo.com", "secret123", null, null);
    }
}