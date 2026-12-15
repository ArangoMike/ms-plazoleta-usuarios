package com.pragma.plazoleta.users.application.handler;

import com.pragma.plazoleta.users.application.dto.request.LoginRequestDto;
import com.pragma.plazoleta.users.application.dto.response.LoginResponseDto;

public interface IAuthHandler {
    LoginResponseDto login(LoginRequestDto requestDto);
}