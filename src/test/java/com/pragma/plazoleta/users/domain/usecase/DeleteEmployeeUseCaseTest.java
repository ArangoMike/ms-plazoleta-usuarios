package com.pragma.plazoleta.users.domain.usecase;

import com.pragma.plazoleta.users.domain.exception.EmployeeDeletionNotAllowedException;
import com.pragma.plazoleta.users.domain.exception.UserNotFoundException;
import com.pragma.plazoleta.users.domain.model.Role;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeleteEmployeeUseCaseTest {

    private static final Long EMPLOYEE_ID = 10L;
    private static final Long OWNER_ID = 2L;
    private static final Long OTHER_OWNER_ID = 3L;

    @Mock
    private IUserPersistencePort userPersistencePort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

    private DeleteEmployeeUseCase deleteEmployeeUseCase;

    @BeforeEach
    void setUp() {
        deleteEmployeeUseCase = new DeleteEmployeeUseCase(userPersistencePort, authenticatedUserPort);
    }

    @Test
    void deleteEmployee_createdByRequester_deletesIt() {
        when(userPersistencePort.findById(EMPLOYEE_ID))
                .thenReturn(Optional.of(user(Role.EMPLOYEE, OWNER_ID)));
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);

        deleteEmployeeUseCase.deleteEmployee(EMPLOYEE_ID);

        verify(userPersistencePort).deleteById(EMPLOYEE_ID);
    }

    @Test
    void deleteEmployee_whenUserDoesNotExist_throwsNotFound() {
        when(userPersistencePort.findById(EMPLOYEE_ID)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> deleteEmployeeUseCase.deleteEmployee(EMPLOYEE_ID));

        verify(userPersistencePort, never()).deleteById(any());
    }

    @Test
    void deleteEmployee_createdByAnotherOwner_throwsNotAllowed() {
        when(userPersistencePort.findById(EMPLOYEE_ID))
                .thenReturn(Optional.of(user(Role.EMPLOYEE, OTHER_OWNER_ID)));
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);

        assertThrows(EmployeeDeletionNotAllowedException.class,
                () -> deleteEmployeeUseCase.deleteEmployee(EMPLOYEE_ID));

        verify(userPersistencePort, never()).deleteById(any());
    }

    @Test
    void deleteEmployee_whenUserIsNotAnEmployee_throwsNotAllowed() {
        when(userPersistencePort.findById(EMPLOYEE_ID))
                .thenReturn(Optional.of(user(Role.OWNER, OWNER_ID)));
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);

        assertThrows(EmployeeDeletionNotAllowedException.class,
                () -> deleteEmployeeUseCase.deleteEmployee(EMPLOYEE_ID));

        verify(userPersistencePort, never()).deleteById(any());
    }

    private User user(Role role, Long createdBy) {
        return new User(EMPLOYEE_ID, "Luis", "Gómez", "1122334455", "+573001112233",
                null, "luis@correo.com", "hash", role, createdBy);
    }
}