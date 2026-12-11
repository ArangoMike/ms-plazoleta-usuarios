package com.pragma.plazoleta.users.application.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record CreateOwnerRequestDto(
        @NotBlank(message = "El nombre es obligatorio")
        String firstName,

        @NotBlank(message = "El apellido es obligatorio")
        String lastName,

        @NotBlank(message = "El documento de identidad es obligatorio")
        @Pattern(regexp = "^\\d+$", message = "El documento de identidad debe ser numérico")
        String documentNumber,

        @NotBlank(message = "El celular es obligatorio")
        @Pattern(regexp = "^(?=.{1,13}$)\\+?\\d+$",
                message = "El celular debe tener máximo 13 caracteres y puede iniciar con +")
        String phone,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser en el pasado")
        LocalDate birthDate,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        String email,

        @NotBlank(message = "La clave es obligatoria")
        String password
) {}