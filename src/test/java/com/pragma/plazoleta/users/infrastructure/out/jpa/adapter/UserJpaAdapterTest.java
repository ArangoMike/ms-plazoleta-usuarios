package com.pragma.plazoleta.users.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.users.domain.exception.DocumentNumberAlreadyExistsException;
import com.pragma.plazoleta.users.domain.exception.EmailAlreadyExistsException;
import com.pragma.plazoleta.users.domain.model.Role;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.infrastructure.out.jpa.entity.RoleEntity;
import com.pragma.plazoleta.users.infrastructure.out.jpa.entity.UserEntity;
import com.pragma.plazoleta.users.infrastructure.out.jpa.mapper.IUserEntityMapper;
import com.pragma.plazoleta.users.infrastructure.out.jpa.repository.IRoleRepository;
import com.pragma.plazoleta.users.infrastructure.out.jpa.repository.IUserRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserJpaAdapterTest {

    @Mock
    private IUserRepository userRepository;
    @Mock
    private IRoleRepository roleRepository;
    @Mock
    private IUserEntityMapper userEntityMapper;

    @InjectMocks
    private UserJpaAdapter userJpaAdapter;

    private User user;
    private UserEntity entity;

    @BeforeEach
    void setUp() {
        user = new User(null, "Carla", "Ríos", "5566778899", "+573009998877",
                null, "carla@correo.com", "bcrypt-hash", Role.CUSTOMER, null);
        entity = new UserEntity();
        when(userEntityMapper.toEntity(user)).thenReturn(entity);
        when(roleRepository.findByName("CUSTOMER")).thenReturn(Optional.of(new RoleEntity()));
    }

    @Test
    void saveUser_whenEmailUniqueConstraintIsViolated_throwsEmailAlreadyExistsException() {
        when(userRepository.saveAndFlush(entity)).thenThrow(uniqueViolation(UserEntity.UK_USERS_EMAIL));

        assertThrows(EmailAlreadyExistsException.class, () -> userJpaAdapter.saveUser(user));
    }

    @Test
    void saveUser_whenDocumentUniqueConstraintIsViolated_throwsDocumentNumberAlreadyExistsException() {
        when(userRepository.saveAndFlush(entity))
                .thenThrow(uniqueViolation(UserEntity.UK_USERS_DOCUMENT_NUMBER));

        assertThrows(DocumentNumberAlreadyExistsException.class, () -> userJpaAdapter.saveUser(user));
    }

    @Test
    void saveUser_whenAnotherConstraintIsViolated_rethrowsOriginalException() {
        DataIntegrityViolationException original = uniqueViolation("users_role_id_fkey");
        when(userRepository.saveAndFlush(entity)).thenThrow(original);

        DataIntegrityViolationException thrown =
                assertThrows(DataIntegrityViolationException.class, () -> userJpaAdapter.saveUser(user));

        assertSame(original, thrown);
    }

    private DataIntegrityViolationException uniqueViolation(String constraintName) {
        ConstraintViolationException cause = new ConstraintViolationException(
                "duplicate key", new SQLException("duplicate key"), constraintName);
        return new DataIntegrityViolationException("could not execute statement", cause);
    }
}