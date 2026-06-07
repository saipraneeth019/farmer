package com.cropdeal.auth;

import com.cropdeal.auth.controller.AuthController;
import com.cropdeal.auth.model.AppUser;
import com.cropdeal.auth.model.RegisterRequest;
import com.cropdeal.auth.repository.AppUserRepository;
import com.cropdeal.auth.security.JwtUtil;
import com.cropdeal.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock AppUserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtUtil jwtUtil;
    @InjectMocks AuthService authService;

    private RegisterRequest makeRequest(String email, String password, String role) {
        RegisterRequest req = new RegisterRequest();
        req.setEmail(email);
        req.setPassword(password);
        req.setRole(role);
        return req;
    }

    private AppUser makeUser(Long id, String email, String role) {
        AppUser user = new AppUser();
        user.setId(id);
        user.setEmail(email);
        user.setRole(role);
        return user;
    }

    @Test
    void register_farmer_success() {
        when(userRepository.existsByEmail("farmer@test.com")).thenReturn(false);
        when(passwordEncoder.encode("pass")).thenReturn("encoded");
        when(userRepository.save(any())).thenReturn(makeUser(1L, "farmer@test.com", "FARMER"));
        Map<String, Object> result = authService.register(makeRequest("farmer@test.com", "pass", "FARMER"));
        assertEquals("farmer@test.com", result.get("email"));
        assertEquals("FARMER", result.get("role"));
        assertEquals("Registration successful. Use POST /api/farmers or /api/dealers to complete your profile.", result.get("message"));
    }

    @Test
    void register_dealer_success() {
        when(userRepository.existsByEmail("dealer@test.com")).thenReturn(false);
        when(passwordEncoder.encode("pass")).thenReturn("encoded");
        when(userRepository.save(any())).thenReturn(makeUser(1L, "dealer@test.com", "DEALER"));
        Map<String, Object> result = authService.register(makeRequest("dealer@test.com", "pass", "DEALER"));
        assertEquals("DEALER", result.get("role"));
    }

    @Test
    void register_admin_success() {
        when(userRepository.existsByEmail("admin@test.com")).thenReturn(false);
        when(passwordEncoder.encode("pass")).thenReturn("encoded");
        when(userRepository.save(any())).thenReturn(makeUser(1L, "admin@test.com", "ADMIN"));
        Map<String, Object> result = authService.register(makeRequest("admin@test.com", "pass", "ADMIN"));
        assertEquals("ADMIN", result.get("role"));
    }

    @Test
    void register_duplicateEmail_throws() {
        when(userRepository.existsByEmail("dup@test.com")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> authService.register(makeRequest("dup@test.com", "pass", "FARMER")));
    }

    @Test
    void register_nullRole_throws() {
        assertThrows(IllegalArgumentException.class, () -> authService.register(makeRequest("test@test.com", "pass", null)));
    }

    @Test
    void register_invalidRole_throws() {
        when(userRepository.existsByEmail("test@test.com")).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> authService.register(makeRequest("test@test.com", "pass", "UNKNOWN")));
    }

    @Test
    void register_nullEmail_throws() {
        assertThrows(IllegalArgumentException.class, () -> authService.register(makeRequest(null, "pass", "FARMER")));
    }

    @Test
    void register_nullPassword_throws() {
        assertThrows(IllegalArgumentException.class, () -> authService.register(makeRequest("test@test.com", null, "FARMER")));
    }

    @Test
    void login_success() {
        AppUser user = makeUser(1L, "test@test.com", "FARMER");
        user.setPassword("encoded");
        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("pass", "encoded")).thenReturn(true);
        when(jwtUtil.generateToken("test@test.com", "FARMER")).thenReturn("jwt-token");
        Map<String, String> result = authService.login("test@test.com", "pass");
        assertEquals("jwt-token", result.get("token"));
        assertEquals("FARMER", result.get("role"));
    }

    @Test
    void login_wrongPassword_throws() {
        AppUser user = makeUser(1L, "test@test.com", "FARMER");
        user.setPassword("encoded");
        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded")).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> authService.login("test@test.com", "wrong"));
    }

    @Test
    void login_userNotFound_throws() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> authService.login("x@x.com", "pass"));
    }

    @Test
    void validateToken_valid() {
        when(jwtUtil.validateToken("tok")).thenReturn(true);
        when(jwtUtil.extractEmail("tok")).thenReturn("a@b.com");
        when(jwtUtil.extractRole("tok")).thenReturn("FARMER");
        Map<String, String> result = authService.validateToken("tok");
        assertEquals("true", result.get("valid"));
        assertEquals("a@b.com", result.get("email"));
        assertEquals("FARMER", result.get("role"));
    }

    @Test
    void validateToken_invalid_throws() {
        when(jwtUtil.validateToken("bad")).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> authService.validateToken("bad"));
    }

    @Test
    void listUsers_returnsAll() {
        when(userRepository.findAll()).thenReturn(List.of(makeUser(1L, "a@b.com", "FARMER")));
        assertEquals(1, authService.listUsers().size());
    }

    @Test
    void getUserByEmail_found() {
        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(makeUser(1L, "a@b.com", "FARMER")));
        AppUser user = authService.getUserByEmail("a@b.com");
        assertEquals("a@b.com", user.getEmail());
    }

    @Test
    void getUserByEmail_notFound_throws() {
        when(userRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> authService.getUserByEmail("x@x.com"));
    }

    @Test
    void registerAsync_returnsResult() throws Exception {
        when(userRepository.existsByEmail("async@test.com")).thenReturn(false);
        when(passwordEncoder.encode("pass")).thenReturn("encoded");
        when(userRepository.save(any())).thenReturn(makeUser(1L, "async@test.com", "FARMER"));
        Map<String, Object> result = authService.registerAsync(makeRequest("async@test.com", "pass", "FARMER")).get();
        assertEquals("async@test.com", result.get("email"));
    }

    @Test
    void seedAdmin_whenNotExists_createsAdmin() {
        when(userRepository.existsByEmail("admin@cropdeal.com")).thenReturn(false);
        when(passwordEncoder.encode("admin@123")).thenReturn("encoded");
        when(userRepository.save(any())).thenReturn(makeUser(1L, "admin@cropdeal.com", "ADMIN"));
        authService.seedAdmin();
        verify(userRepository).save(any());
    }

    @Test
    void seedAdmin_whenAlreadyExists_skips() {
        when(userRepository.existsByEmail("admin@cropdeal.com")).thenReturn(true);
        authService.seedAdmin();
        verify(userRepository, never()).save(any());
    }

    // Controller tests
    @Mock AuthService authServiceMock;
    @InjectMocks AuthController authController;

    @Test
    void controller_register_returns200() {
        when(authServiceMock.register(any())).thenReturn(Map.of("email", "a@b.com", "role", "FARMER", "message", "Registration successful. Use POST /api/farmers or /api/dealers to complete your profile."));
        ResponseEntity<Map<String, Object>> response = authController.register(makeRequest("a@b.com", "pass", "FARMER"));
        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void controller_login_returns200() {
        when(authServiceMock.login("a@b.com", "pass")).thenReturn(Map.of("token", "tok"));
        ResponseEntity<Map<String, String>> response = authController.login(Map.of("email", "a@b.com", "password", "pass"));
        assertEquals(200, response.getStatusCode().value());
        assertEquals("tok", response.getBody().get("token"));
    }

    @Test
    void controller_login_missingEmail_throws() {
        assertThrows(IllegalArgumentException.class, () -> authController.login(Map.of("password", "pass")));
    }

    @Test
    void controller_login_missingPassword_throws() {
        assertThrows(IllegalArgumentException.class, () -> authController.login(Map.of("email", "a@b.com")));
    }

    @Test
    void controller_validate_returns200() {
        when(authServiceMock.validateToken("tok")).thenReturn(Map.of("valid", "true"));
        ResponseEntity<Map<String, String>> response = authController.validate(Map.of("token", "tok"));
        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void controller_validate_missingToken_throws() {
        assertThrows(IllegalArgumentException.class, () -> authController.validate(Map.of()));
    }

    @Test
    void controller_listUsers_returns200() {
        when(authServiceMock.listUsers()).thenReturn(List.of(makeUser(1L, "a@b.com", "FARMER")));
        ResponseEntity<?> response = authController.listUsers();
        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void controller_getUserByEmail_returns200() {
        when(authServiceMock.getUserByEmail("a@b.com")).thenReturn(makeUser(1L, "a@b.com", "FARMER"));
        ResponseEntity<AppUser> response = authController.getUserByEmail("a@b.com");
        assertEquals(200, response.getStatusCode().value());
        assertEquals("a@b.com", response.getBody().getEmail());
    }

    @Test
    void appUser_gettersSetters() {
        AppUser user = new AppUser();
        user.setId(1L);
        user.setEmail("test@test.com");
        user.setPassword("pass");
        user.setRole("FARMER");
        assertEquals(1L, user.getId());
        assertEquals("test@test.com", user.getEmail());
        assertEquals("pass", user.getPassword());
        assertEquals("FARMER", user.getRole());
    }

    @Test
    void registerRequest_gettersSetters() {
        RegisterRequest req = makeRequest("test@test.com", "pass", "FARMER");
        assertEquals("test@test.com", req.getEmail());
        assertEquals("pass", req.getPassword());
        assertEquals("FARMER", req.getRole());
    }
}
