package com.pragma.plazoleta.users.infrastructure.configuration;

import com.pragma.plazoleta.users.domain.api.ICreateOwnerServicePort;
import com.pragma.plazoleta.users.domain.api.IGetUserServicePort;
import com.pragma.plazoleta.users.domain.spi.IPasswordEncoderPort;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;
import com.pragma.plazoleta.users.domain.usecase.CreateOwnerUseCase;
import com.pragma.plazoleta.users.domain.usecase.GetUserUseCase;
import com.pragma.plazoleta.users.infrastructure.out.jpa.adapter.UserJpaAdapter;
import com.pragma.plazoleta.users.infrastructure.out.jpa.mapper.IUserEntityMapper;
import com.pragma.plazoleta.users.infrastructure.out.jpa.repository.IRoleRepository;
import com.pragma.plazoleta.users.infrastructure.out.jpa.repository.IUserRepository;
import com.pragma.plazoleta.users.infrastructure.out.security.BCryptPasswordEncoderAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {

    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final IUserEntityMapper userEntityMapper;

    @Bean
    public IUserPersistencePort userPersistencePort() {
        return new UserJpaAdapter(userRepository, roleRepository, userEntityMapper);
    }

    @Bean
    public IPasswordEncoderPort passwordEncoderPort() {
        return new BCryptPasswordEncoderAdapter();
    }

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public ICreateOwnerServicePort createOwnerServicePort() {
        return new CreateOwnerUseCase(userPersistencePort(), passwordEncoderPort(), clock());
    }

    @Bean
    public IGetUserServicePort getUserServicePort() {
        return new GetUserUseCase(userPersistencePort());
    }
}