package com.cropdeal.auth.service;

import com.cropdeal.auth.model.AppUser;
import com.cropdeal.auth.model.RegisterRequest;
import com.cropdeal.auth.repository.AppUserRepository;
import com.cropdeal.auth.security.JwtUtil;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(AppUserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // Seed default admin on startup
    @PostConstruct
    public void seedAdmin() {
        if (!userRepository.existsByEmail("admin@cropdeal.com")) {
            AppUser admin = new AppUser();
            admin.setEmail("admin@cropdeal.com");
            admin.setPassword(passwordEncoder.encode("admin@123"));
            admin.setRole("ADMIN");
            userRepository.save(admin);
            logger.info("Default admin created: admin@cropdeal.com / admin@123");
        }
    }

    public Map<String, Object> register(RegisterRequest request) {
        if (request.getEmail() == null || request.getPassword() == null || request.getRole() == null) {
            throw new IllegalArgumentException("Email, password and role are required");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        String role = request.getRole().toUpperCase();
        if (!role.equals("FARMER") && !role.equals("DEALER") && !role.equals("ADMIN")) {
            throw new IllegalArgumentException("Role must be FARMER, DEALER or ADMIN");
        }

        AppUser user = new AppUser();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        userRepository.save(user);
        logger.info("Registered user: {} with role: {}", user.getEmail(), role);

        return Map.of("email", user.getEmail(), "role", role, "message", "Registration successful. Use POST /api/farmers or /api/dealers to complete your profile.");
    }

    public Map<String, String> login(String email, String password) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
        logger.info("User logged in: {}", email);
        return Map.of("token", token, "role", user.getRole(), "email", email);
    }

    public Map<String, String> validateToken(String token) {
        if (!jwtUtil.validateToken(token)) {
            throw new IllegalArgumentException("Invalid or expired token");
        }
        return Map.of(
                "email", jwtUtil.extractEmail(token),
                "role", jwtUtil.extractRole(token),
                "valid", "true"
        );
    }

    // Used by farmer-service and dealer-service to fetch email+password from authdb
    public AppUser getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }

    public List<AppUser> listUsers() {
        return userRepository.findAll();
    }

    @Async
    public CompletableFuture<Map<String, Object>> registerAsync(RegisterRequest request) {
        return CompletableFuture.completedFuture(register(request));
    }
}
