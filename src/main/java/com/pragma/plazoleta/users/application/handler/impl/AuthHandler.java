package com.pragma.plazoleta.users.application.handler.impl;

import com.pragma.plazoleta.users.application.dto.request.LoginRequestDto;
import com.pragma.plazoleta.users.application.dto.response.LoginResponseDto;
import com.pragma.plazoleta.users.application.handler.IAuthHandler;
import com.pragma.plazoleta.users.domain.api.ILoginServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthHandler implements IAuthHandler {

    private static final String TOKEN_TYPE = "Bearer";

    private final ILoginServicePort loginServicePort;

    @Override
    public LoginResponseDto login(LoginRequestDto requestDto) {
        String token = loginServicePort.login(requestDto.email(), requestDto.password());
        return new LoginResponseDto(token, TOKEN_TYPE);
    }
}