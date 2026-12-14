package com.pragma.plazoleta.users.application.dto.response;

public record UserResponseDto(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String role
) {}
