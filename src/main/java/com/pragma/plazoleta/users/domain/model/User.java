package com.pragma.plazoleta.users.domain.model;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Long id;
    private String firstName;
    private String lastName;
    private String documentNumber;
    private String phone;
    private LocalDate birthDate;
    private String email;
    private String password;
    private Role role;
    private Long createdBy;

    public boolean isEmployeeCreatedBy(Long ownerId) {
        return role == Role.EMPLOYEE && createdBy != null && createdBy.equals(ownerId);
    }
}