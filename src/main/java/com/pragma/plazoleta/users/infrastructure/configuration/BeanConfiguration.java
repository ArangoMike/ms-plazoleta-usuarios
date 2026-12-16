package com.pragma.plazoleta.users.infrastructure.configuration;

import com.pragma.plazoleta.users.domain.api.ICreateCustomerServicePort;
import com.pragma.plazoleta.users.domain.api.ICreateEmployeeServicePort;
import com.pragma.plazoleta.users.domain.api.ICreateOwnerServicePort;
import com.pragma.plazoleta.users.domain.api.IDeleteEmployeeServicePort;
import com.pragma.plazoleta.users.domain.api.IGetUserServicePort;
import com.pragma.plazoleta.users.domain.api.ILoginServicePort;
import com.pragma.plazoleta.users.domain.service.UserUniquenessValidator;
import com.pragma.plazoleta.users.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.users.domain.spi.IPasswordEncoderPort;
import com.pragma.plazoleta.users.domain.spi.ITokenGeneratorPort;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;
import com.pragma.plazoleta.users.domain.usecase.CreateCustomerUseCase;
import com.pragma.plazoleta.users.domain.usecase.CreateEmployeeUseCase;
import com.pragma.plazoleta.users.domain.usecase.CreateOwnerUseCase;
import com.pragma.plazoleta.users.domain.usecase.DeleteEmployeeUseCase;
import com.pragma.plazoleta.users.domain.usecase.GetUserUseCase;
import com.pragma.plazoleta.users.domain.usecase.LoginUseCase;
import com.pragma.plazoleta.users.infrastructure.out.jpa.adapter.UserJpaAdapter;
import com.pragma.plazoleta.users.infrastructure.out.jpa.mapper.IUserEntityMapper;
import com.pragma.plazoleta.users.infrastructure.out.jpa.repository.IRoleRepository;
import com.pragma.plazoleta.users.infrastructure.out.jpa.repository.IUserRepository;
import com.pragma.plazoleta.users.infrastructure.out.security.BCryptPasswordEncoderAdapter;
import com.pragma.plazoleta.users.infrastructure.out.security.JwtAuthenticatedUserAdapter;
import com.pragma.plazoleta.users.infrastructure.out.security.JwtTokenGeneratorAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtEncoder;

import java.time.Clock;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {

    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final IUserEntityMapper userEntityMapper;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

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
    public IAuthenticatedUserPort authenticatedUserPort() {
        return new JwtAuthenticatedUserAdapter();
    }

    @Bean
    public UserUniquenessValidator userUniquenessValidator() {
        return new UserUniquenessValidator(userPersistencePort());
    }

    @Bean
    public ITokenGeneratorPort tokenGeneratorPort() {
        return new JwtTokenGeneratorAdapter(jwtEncoder, jwtProperties, clock());
    }

    @Bean
    public ICreateOwnerServicePort createOwnerServicePort() {
        return new CreateOwnerUseCase(userPersistencePort(), passwordEncoderPort(),
                userUniquenessValidator(), clock());
    }

    @Bean
    public ICreateEmployeeServicePort createEmployeeServicePort() {
        return new CreateEmployeeUseCase(userPersistencePort(), passwordEncoderPort(),
                userUniquenessValidator(), authenticatedUserPort());
    }

    @Bean
    public ICreateCustomerServicePort createCustomerServicePort() {
        return new CreateCustomerUseCase(userPersistencePort(), passwordEncoderPort(),
                userUniquenessValidator());
    }

    @Bean
    public IDeleteEmployeeServicePort deleteEmployeeServicePort() {
        return new DeleteEmployeeUseCase(userPersistencePort(), authenticatedUserPort());
    }

    @Bean
    public IGetUserServicePort getUserServicePort() {
        return new GetUserUseCase(userPersistencePort());
    }

    @Bean
    public ILoginServicePort loginServicePort() {
        return new LoginUseCase(userPersistencePort(), passwordEncoderPort(), tokenGeneratorPort());
    }
}