package com.pragma.plazoleta.users.infrastructure.out.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "users",
        uniqueConstraints = {
                @UniqueConstraint(name = UserEntity.UK_USERS_EMAIL, columnNames = "email"),
                @UniqueConstraint(name = UserEntity.UK_USERS_DOCUMENT_NUMBER, columnNames = "document_number")
        })
@Getter
@Setter
@NoArgsConstructor
public class UserEntity {
    public static final String UK_USERS_EMAIL = "uk_users_email";
    public static final String UK_USERS_DOCUMENT_NUMBER = "uk_users_document_number";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String firstName;

    @Column(nullable = false, length = 50)
    private String lastName;

    @Column(nullable = false, length = 20)
    private String documentNumber;

    @Column(nullable = false, length = 13)
    private String phone;

    @Column
    private LocalDate birthDate;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "role_id")
    private RoleEntity role;

    @Column(name = "created_by")
    private Long createdBy;
}