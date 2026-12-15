package com.pragma.plazoleta.users.domain.api;

public interface ILoginServicePort {
    String login(String email, String rawPassword);
}