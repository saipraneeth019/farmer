package com.cropdeal.auth.controller;

import com.cropdeal.auth.model.AppUser;
import com.cropdeal.auth.model.RegisterRequest;
import com.cropdeal.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Register, login and validate JWT tokens")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Register with email, password and role (FARMER/DEALER/ADMIN)")
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        logger.info("Registering user: {}", request.getEmail());
        return ResponseEntity.ok(authService.register(request));
    }

    @Operation(summary = "Login with email and password to get JWT token")
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> request) {
        if (request.get("email") == null || request.get("password") == null) {
            throw new IllegalArgumentException("Email and password are required");
        }
        logger.info("Login attempt for: {}", request.get("email"));
        return ResponseEntity.ok(authService.login(request.get("email"), request.get("password")));
    }

    @Operation(summary = "Validate JWT token")
    @PostMapping("/validate")
    public ResponseEntity<Map<String, String>> validate(@RequestBody Map<String, String> request) {
        if (request.get("token") == null) throw new IllegalArgumentException("Token is required");
        return ResponseEntity.ok(authService.validateToken(request.get("token")));
    }

    @Operation(summary = "Get user by email (used internally by farmer/dealer services)")
    @GetMapping("/user/{email}")
    public ResponseEntity<AppUser> getUserByEmail(@PathVariable String email) {
        return ResponseEntity.ok(authService.getUserByEmail(email));
    }

    @Operation(summary = "List all users")
    @GetMapping("/users")
    public ResponseEntity<?> listUsers() {
        return ResponseEntity.ok(authService.listUsers());
    }
}
