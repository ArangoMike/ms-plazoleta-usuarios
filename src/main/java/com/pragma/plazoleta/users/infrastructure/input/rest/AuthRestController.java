package com.pragma.plazoleta.users.infrastructure.input.rest;

import com.pragma.plazoleta.users.application.dto.request.LoginRequestDto;
import com.pragma.plazoleta.users.application.dto.response.LoginResponseDto;
import com.pragma.plazoleta.users.application.handler.IAuthHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthRestController {

    private final IAuthHandler authHandler;

    @Operation(summary = "Iniciar sesión",
            description = "Valida correo y clave y devuelve un JWT firmado con RS256. "
                    + "Envíe el token en el header Authorization: Bearer <token>.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "Credenciales válidas, se devuelve el token")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Correo o clave incorrectos", content = @Content)
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto requestDto) {
        return ResponseEntity.ok(authHandler.login(requestDto));
    }
}