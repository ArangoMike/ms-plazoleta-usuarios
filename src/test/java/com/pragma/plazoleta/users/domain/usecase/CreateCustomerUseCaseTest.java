package com.pragma.plazoleta.users.domain.usecase;

import com.pragma.plazoleta.users.domain.exception.DocumentNumberAlreadyExistsException;
import com.pragma.plazoleta.users.domain.exception.EmailAlreadyExistsException;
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
class CreateCustomerUseCaseTest {

    @Mock
    private IUserPersistencePort userPersistencePort;
    @Mock
    private IPasswordEncoderPort passwordEncoderPort;

    private CreateCustomerUseCase createCustomerUseCase;

    @BeforeEach
    void setUp() {
        createCustomerUseCase = new CreateCustomerUseCase(userPersistencePort, passwordEncoderPort,
                new UserUniquenessValidator(userPersistencePort));
    }

    @Test
    void createCustomer_withValidData_assignsCustomerRoleAndEncodedPassword() {
        User user = newCustomer();
        when(userPersistencePort.existsByEmail(user.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(user.getDocumentNumber())).thenReturn(false);
        when(passwordEncoderPort.encode("secret123")).thenReturn("bcrypt-hash");
        when(userPersistencePort.saveUser(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = createCustomerUseCase.createCustomer(user);

        assertEquals(Role.CUSTOMER, result.getRole());
        assertEquals("bcrypt-hash", result.getPassword());
        verify(userPersistencePort).saveUser(user);
    }

    @Test
    void createCustomer_ignoresRoleIdBirthDateAndCreatorSentByTheClient() {
        User user = newCustomer();
        user.setId(99L);
        user.setRole(Role.ADMIN);
        user.setBirthDate(LocalDate.of(1990, 1, 1));
        user.setCreatedBy(5L);
        when(userPersistencePort.existsByEmail(user.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(user.getDocumentNumber())).thenReturn(false);
        when(passwordEncoderPort.encode("secret123")).thenReturn("bcrypt-hash");
        when(userPersistencePort.saveUser(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = createCustomerUseCase.createCustomer(user);

        assertEquals(Role.CUSTOMER, result.getRole());
        assertNull(result.getId());
        assertNull(result.getBirthDate());
        assertNull(result.getCreatedBy());
    }

    @Test
    void createCustomer_whenEmailAlreadyExists_throwsExceptionAndDoesNotSave() {
        User user = newCustomer();
        when(userPersistencePort.existsByEmail(user.getEmail())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> createCustomerUseCase.createCustomer(user));

        verify(userPersistencePort, never()).saveUser(any());
        verifyNoInteractions(passwordEncoderPort);
    }

    @Test
    void createCustomer_whenDocumentNumberAlreadyExists_throwsExceptionAndDoesNotSave() {
        User user = newCustomer();
        when(userPersistencePort.existsByEmail(user.getEmail())).thenReturn(false);
        when(userPersistencePort.existsByDocumentNumber(user.getDocumentNumber())).thenReturn(true);

        assertThrows(DocumentNumberAlreadyExistsException.class,
                () -> createCustomerUseCase.createCustomer(user));

        verify(userPersistencePort, never()).saveUser(any());
        verifyNoInteractions(passwordEncoderPort);
    }

    private User newCustomer() {
        return new User(null, "Carla", "Ríos", "5566778899", "+573009998877",
                null, "carla@correo.com", "secret123", null, null);
    }
}