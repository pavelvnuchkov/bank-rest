package com.test.Bank_REST.controller;

import com.test.Bank_REST.dto.AuthDto;
import com.test.Bank_REST.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController

public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager manager;

    public AuthController(AuthService authService, AuthenticationManager manager) {
        this.authService = authService;
        this.manager = manager;
    }

    @PostMapping(path = "/login")
    @Operation(summary = "Авторизация пользователя",
            description = "Возвращает JWT токен для доступа к защищенным endpoints")

    public ResponseEntity<String> createJwtToken(@RequestBody AuthDto authDto) {
        return new ResponseEntity<>(authService.createJwtToken(authDto), HttpStatus.OK);
    }
}
