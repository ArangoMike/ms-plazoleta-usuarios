package com.pragma.plazoleta.users.application.handler;

import com.pragma.plazoleta.users.application.dto.request.CreateOwnerRequestDto;
import com.pragma.plazoleta.users.application.dto.response.UserResponseDto;

public interface IUserHandler {
    UserResponseDto createOwner(CreateOwnerRequestDto requestDto);
    UserResponseDto getUserById(Long id);
}