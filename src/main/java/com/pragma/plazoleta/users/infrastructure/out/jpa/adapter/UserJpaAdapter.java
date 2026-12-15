package com.pragma.plazoleta.users.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.domain.spi.IUserPersistencePort;
import com.pragma.plazoleta.users.infrastructure.out.jpa.entity.RoleEntity;
import com.pragma.plazoleta.users.infrastructure.out.jpa.entity.UserEntity;
import com.pragma.plazoleta.users.infrastructure.out.jpa.mapper.IUserEntityMapper;
import com.pragma.plazoleta.users.infrastructure.out.jpa.repository.IRoleRepository;
import com.pragma.plazoleta.users.infrastructure.out.jpa.repository.IUserRepository;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
public class UserJpaAdapter implements IUserPersistencePort {

    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final IUserEntityMapper userEntityMapper;

    @Override
    public User saveUser(User user) {
        UserEntity entity = userEntityMapper.toEntity(user);
        entity.setRole(findRoleEntity(user));
        return userEntityMapper.toUser(userRepository.save(entity));
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByDocumentNumber(String documentNumber) {
        return userRepository.existsByDocumentNumber(documentNumber);
    }

    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id).map(userEntityMapper::toUser);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email).map(userEntityMapper::toUser);
    }

    @Override
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    private RoleEntity findRoleEntity(User user) {
        return roleRepository.findByName(user.getRole().name())
                .orElseThrow(() -> new IllegalStateException(
                        "Role not configured in database: " + user.getRole()));
    }
}