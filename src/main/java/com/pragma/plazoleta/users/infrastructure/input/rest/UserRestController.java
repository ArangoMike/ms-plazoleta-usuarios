package com.pragma.plazoleta.users.infrastructure.input.rest;

import com.pragma.plazoleta.users.application.dto.request.CreateCustomerRequestDto;
import com.pragma.plazoleta.users.application.dto.request.CreateEmployeeRequestDto;
import com.pragma.plazoleta.users.application.dto.request.CreateOwnerRequestDto;
import com.pragma.plazoleta.users.application.dto.response.UserResponseDto;
import com.pragma.plazoleta.users.application.handler.IUserHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserRestController {

    private final IUserHandler userHandler;

    @Operation(summary = "Crear un usuario propietario",
            description = "Solo un ADMINISTRADOR puede crearlo. El rol PROPIETARIO lo asigna el sistema; "
                    + "no se recibe en la petición.")
    @ApiResponse(responseCode = "201", description = "Propietario creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o usuario menor de edad", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario autenticado no es administrador", content = @Content)
    @ApiResponse(responseCode = "409", description = "El correo o el documento ya están registrados", content = @Content)
    @PostMapping("/owners")
    public ResponseEntity<UserResponseDto> createOwner(
            @Valid @RequestBody CreateOwnerRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userHandler.createOwner(requestDto));
    }

    @Operation(summary = "Consultar un usuario por id",
            description = "Requiere un token válido. Lo usa Plazoleta (reenviando el token del usuario) "
                    + "para validar el rol del propietario.")
    @ApiResponse(responseCode = "200", description = "Usuario encontrado")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "404", description = "El usuario no existe", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userHandler.getUserById(id));
    }

    @Operation(summary = "Crear un usuario empleado",
            description = "Solo un PROPIETARIO. El rol EMPLEADO lo asigna el sistema. Lo invoca Plazoleta "
                    + "(reenviando el token del propietario) como parte de la creación del empleado de un "
                    + "restaurante: la asociación empleado-restaurante se guarda en Plazoleta.")
    @ApiResponse(responseCode = "201", description = "Empleado creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario autenticado no es propietario", content = @Content)
    @ApiResponse(responseCode = "409", description = "El correo o el documento ya están registrados", content = @Content)
    @PostMapping("/employees")
    public ResponseEntity<UserResponseDto> createEmployee(
            @Valid @RequestBody CreateEmployeeRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userHandler.createEmployee(requestDto));
    }

    @Operation(summary = "Crear una cuenta de cliente",
            description = "Público: cualquier persona puede registrarse sin iniciar sesión. El rol CLIENTE lo "
                    + "asigna el sistema; no se recibe en la petición. Para operar después, el cliente inicia "
                    + "sesión en /api/v1/auth/login.")
    @ApiResponse(responseCode = "201", description = "Cliente creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "409", description = "El correo o el documento ya están registrados", content = @Content)
    @SecurityRequirements
    @PostMapping("/customers")
    public ResponseEntity<UserResponseDto> createCustomer(
            @Valid @RequestBody CreateCustomerRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userHandler.createCustomer(requestDto));
    }

    @Operation(summary = "Eliminar un usuario empleado (compensación)",
            description = "Solo un PROPIETARIO, y únicamente sobre empleados que él mismo creó. Plazoleta lo usa "
                    + "para deshacer la creación del usuario si no logra asociarlo al restaurante.")
    @ApiResponse(responseCode = "204", description = "Empleado eliminado")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "No es propietario, o el usuario no es un empleado creado por él", content = @Content)
    @ApiResponse(responseCode = "404", description = "El usuario no existe", content = @Content)
    @DeleteMapping("/employees/{employeeId}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long employeeId) {
        userHandler.deleteEmployee(employeeId);
        return ResponseEntity.noContent().build();
    }
}