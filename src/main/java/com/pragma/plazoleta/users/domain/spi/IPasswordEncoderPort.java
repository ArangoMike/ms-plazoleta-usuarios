package com.pragma.plazoleta.users.domain.spi;

@FunctionalInterface
public interface IPasswordEncoderPort {
    String encode(String rawPassword);
}