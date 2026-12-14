package com.pragma.plazoleta.users.application.handler.impl;

import com.pragma.plazoleta.users.application.dto.request.CreateOwnerRequestDto;
import com.pragma.plazoleta.users.application.dto.response.UserResponseDto;
import com.pragma.plazoleta.users.application.handler.IUserHandler;
import com.pragma.plazoleta.users.application.mapper.IUserRequestMapper;
import com.pragma.plazoleta.users.application.mapper.IUserResponseMapper;
import com.pragma.plazoleta.users.domain.api.ICreateOwnerServicePort;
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
    private final IGetUserServicePort getUserServicePort;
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
    public UserResponseDto getUserById(Long id) {
        return userResponseMapper.toResponse(getUserServicePort.getUserById(id));
    }
}