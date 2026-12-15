package com.pragma.plazoleta.users.application.dto.response;

public record LoginResponseDto(
        String accessToken,
        String tokenType
) {}