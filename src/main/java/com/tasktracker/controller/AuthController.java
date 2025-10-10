package com.tasktracker.controller;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tasktracker.dto.AuthResponse;
import com.tasktracker.dto.LoginRequest;
import com.tasktracker.dto.RegisterRequest;
import com.tasktracker.service.AuthService;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * REST Controller for handling authentication-related operations.
 * Provides endpoints for user registration, login, and logout.
 *
 * This controller implements stateless authentication using JWT tokens.
 * After successful authentication, clients receive a JWT token that should
 * be included in subsequent requests in the Authorization header.
 *
 * @author TaskTracker
 * @version 1.0
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registers a new user in the system.
     *
     * @param req The registration request containing username, email, and password
     * @return ResponseEntity with success message
     * @throws RuntimeException if username or email already exists
     */
    @PostMapping("/register")
    public ResponseEntity<String> register(@Validated @RequestBody RegisterRequest req) {
        authService.register(req);
        return ResponseEntity.ok("User registered successfully");
    }

    /**
     * Authenticates a user and provides a JWT token.
     *
     * @param req The login request containing username/email and password
     * @return ResponseEntity containing the JWT token and token type
     * @throws RuntimeException if credentials are invalid
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        AuthResponse res = authService.login(req);
        return ResponseEntity.ok(res);
    }

    /**
     * Handles user logout.
     * In a stateless JWT implementation, this primarily serves to let the client
     * know to discard the token.
     *
     * @param authorization The current authorization token (optional)
     * @return ResponseEntity with logout confirmation
     */
    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        // Stateless JWT: client discards token; server doesn't check logout state
        return ResponseEntity.ok("Logged out");
    }
}