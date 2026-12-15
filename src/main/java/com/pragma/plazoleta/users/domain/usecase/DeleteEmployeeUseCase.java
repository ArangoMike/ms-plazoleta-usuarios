package com.pragma.plazoleta.users.domain.usecase;

import com.pragma.plazoleta.users.domain.api.IDeleteEmployeeServicePort;
import com.pragma.plazoleta.users.domain.exception.EmployeeDeletionNotAllowedException;
import com.pragma.plazoleta.users.domain.exception.UserNotFoundException;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;

public class DeleteEmployeeUseCase implements IDeleteEmployeeServicePort {

    private final IUserPersistencePort userPersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public DeleteEmployeeUseCase(IUserPersistencePort userPersistencePort,
                                 IAuthenticatedUserPort authenticatedUserPort) {
        this.userPersistencePort = userPersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    @Override
    public void deleteEmployee(Long employeeId) {
        User employee = userPersistencePort.findById(employeeId)
                .orElseThrow(UserNotFoundException::new);

        if (!employee.isEmployeeCreatedBy(authenticatedUserPort.getCurrentUserId())) {
            throw new EmployeeDeletionNotAllowedException();
        }

        userPersistencePort.deleteById(employeeId);
    }
}