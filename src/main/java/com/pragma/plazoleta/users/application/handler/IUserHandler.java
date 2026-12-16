package com.pragma.plazoleta.users.application.handler;

import com.pragma.plazoleta.users.application.dto.request.CreateCustomerRequestDto;
import com.pragma.plazoleta.users.application.dto.request.CreateEmployeeRequestDto;
import com.pragma.plazoleta.users.application.dto.request.CreateOwnerRequestDto;
import com.pragma.plazoleta.users.application.dto.response.UserResponseDto;

public interface IUserHandler {
    UserResponseDto createOwner(CreateOwnerRequestDto requestDto);
    UserResponseDto createEmployee(CreateEmployeeRequestDto requestDto);
    UserResponseDto createCustomer(CreateCustomerRequestDto requestDto);
    UserResponseDto getUserById(Long id);
    void deleteEmployee(Long employeeId);
}