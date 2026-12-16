package com.pragma.plazoleta.users.application.handler.impl;

import com.pragma.plazoleta.users.application.dto.request.CreateCustomerRequestDto;
import com.pragma.plazoleta.users.application.dto.request.CreateEmployeeRequestDto;
import com.pragma.plazoleta.users.application.dto.request.CreateOwnerRequestDto;
import com.pragma.plazoleta.users.application.dto.response.UserResponseDto;
import com.pragma.plazoleta.users.application.handler.IUserHandler;
import com.pragma.plazoleta.users.application.mapper.IUserRequestMapper;
import com.pragma.plazoleta.users.application.mapper.IUserResponseMapper;
import com.pragma.plazoleta.users.domain.api.ICreateCustomerServicePort;
import com.pragma.plazoleta.users.domain.api.ICreateEmployeeServicePort;
import com.pragma.plazoleta.users.domain.api.ICreateOwnerServicePort;
import com.pragma.plazoleta.users.domain.api.IDeleteEmployeeServicePort;
import com.pragma.plazoleta.users.domain.api.IGetUserServicePort;
import com.pragma.plazoleta.users.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserHandler implements IUserHandler {

    private final ICreateOwnerServicePort createOwnerServicePort;
    private final ICreateEmployeeServicePort createEmployeeServicePort;
    private final ICreateCustomerServicePort createCustomerServicePort;
    private final IGetUserServicePort getUserServicePort;
    private final IDeleteEmployeeServicePort deleteEmployeeServicePort;
    private final IUserRequestMapper userRequestMapper;
    private final IUserResponseMapper userResponseMapper;

    @Override
    @Transactional
    public UserResponseDto createOwner(CreateOwnerRequestDto requestDto) {
        User user = userRequestMapper.toUser(requestDto);
        User createdOwner = createOwnerServicePort.createOwner(user);
        return userResponseMapper.toResponse(createdOwner);
    }

    @Override
    @Transactional
    public UserResponseDto createEmployee(CreateEmployeeRequestDto requestDto) {
        User user = userRequestMapper.toUser(requestDto);
        User createdEmployee = createEmployeeServicePort.createEmployee(user);
        return userResponseMapper.toResponse(createdEmployee);
    }

    @Override
    @Transactional
    public UserResponseDto createCustomer(CreateCustomerRequestDto requestDto) {
        User user = userRequestMapper.toUser(requestDto);
        User createdCustomer = createCustomerServicePort.createCustomer(user);
        return userResponseMapper.toResponse(createdCustomer);
    }

    @Override
    public UserResponseDto getUserById(Long id) {
        return userResponseMapper.toResponse(getUserServicePort.getUserById(id));
    }

    @Override
    @Transactional
    public void deleteEmployee(Long employeeId) {
        deleteEmployeeServicePort.deleteEmployee(employeeId);
    }
}