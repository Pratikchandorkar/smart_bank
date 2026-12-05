package com.smartbank.smartbank.auth.service;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartbank.smartbank.auth.dto.AuthResponse;
import com.smartbank.smartbank.auth.dto.LoginRequest;
import com.smartbank.smartbank.auth.dto.RegisterRequest;
import com.smartbank.smartbank.auth.dto.UserResponse;
import com.smartbank.smartbank.auth.entity.Role;
import com.smartbank.smartbank.auth.entity.User;
import com.smartbank.smartbank.auth.repository.RoleRepository;
import com.smartbank.smartbank.auth.repository.UserRepository;
import com.smartbank.smartbank.auth.security.JwtService;
import com.smartbank.smartbank.common.exception.EmailAlreadyExistsException;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final CustomUserDetailsService userDetailsService;

    private final JwtService jwtService;

    @Transactional
    public UserResponse register(RegisterRequest request) {

        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(
                    "An account with this email already exists");
        }

        Role customerRole = roleRepository
        .findByName(Role.RoleName.CUSTOMER)
        .orElseThrow(() ->
        new IllegalStateException(
        "CUSTOMER role is missing. Check Flyway migration."
        )
        );

        // Role customerRole = roleRepository
        // .findByName("CUSTOMER")
        // .orElseThrow(() -> 
        // new IllegalStateException(
        // "CUSTOMER role is missing. Check Flyway migration."
        // )
        // );

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .enabled(true)
                .roles(Set.of(customerRole))
                .build();

        User savedUser = userRepository.save(user);

        return mapToUserResponse(savedUser);
    }

    public AuthResponse login(LoginRequest request) {

        String email = normalizeEmail(request.email());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.password()));

        var userDetails = userDetailsService.loadUserByUsername(email);

        String token = jwtService.generateToken(userDetails);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpiration() / 1000,
                mapToUserResponse(user));
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {

        User user = userRepository.findByEmail(
                normalizeEmail(email)).orElseThrow(() -> new IllegalStateException("User not found"));

        return mapToUserResponse(user);
    }

    private UserResponse mapToUserResponse(User user) {

        Set<String> roles = user.getRoles()
                .stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                roles);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
