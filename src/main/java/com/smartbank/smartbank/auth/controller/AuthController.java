package com.smartbank.smartbank.auth.controller;



import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import com.smartbank.smartbank.auth.dto.AuthResponse;
import com.smartbank.smartbank.auth.dto.LoginRequest;
import com.smartbank.smartbank.auth.dto.RegisterRequest;
import com.smartbank.smartbank.auth.dto.UserResponse;
import com.smartbank.smartbank.auth.service.AuthService;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
        @Valid @RequestBody RegisterRequest request
    ) {

        UserResponse response = authService.register(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
        @Valid @RequestBody LoginRequest request
    ) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
        Authentication authentication
    ) {

        UserResponse response = authService.getCurrentUser(
            authentication.getName()
        );

        return ResponseEntity.ok(response);
    }
}

