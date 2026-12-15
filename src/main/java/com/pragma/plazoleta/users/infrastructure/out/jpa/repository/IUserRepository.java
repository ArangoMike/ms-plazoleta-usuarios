package com.pragma.plazoleta.users.infrastructure.out.jpa.repository;

import com.pragma.plazoleta.users.infrastructure.out.jpa.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IUserRepository extends JpaRepository<UserEntity, Long> {
    boolean existsByEmail(String email);

    boolean existsByDocumentNumber(String documentNumber);

    Optional<UserEntity> findByEmail(String email);
}