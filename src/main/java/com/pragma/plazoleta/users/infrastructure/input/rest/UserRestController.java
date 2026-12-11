package com.pragma.plazoleta.users.infrastructure.input.rest;

import com.pragma.plazoleta.users.application.dto.request.CreateOwnerRequestDto;
import com.pragma.plazoleta.users.application.dto.response.UserResponseDto;
import com.pragma.plazoleta.users.application.handler.IUserHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
            description = "El rol PROPIETARIO lo asigna el sistema; no se recibe en la petición.")
    @ApiResponse(responseCode = "201", description = "Propietario creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o usuario menor de edad", content = @Content)
    @ApiResponse(responseCode = "409", description = "El correo ya está registrado", content = @Content)
    @PostMapping("/owners")
    public ResponseEntity<UserResponseDto> createOwner(
            @Valid @RequestBody CreateOwnerRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userHandler.createOwner(requestDto));
    }
}