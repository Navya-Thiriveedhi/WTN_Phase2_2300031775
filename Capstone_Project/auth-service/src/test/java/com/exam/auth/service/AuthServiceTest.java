package com.exam.auth.service;

import com.exam.auth.dto.AuthResponse;
import com.exam.auth.dto.LoginRequest;
import com.exam.auth.dto.RegisterRequest;
import com.exam.auth.model.User;
import com.exam.auth.repository.UserRepository;
import com.exam.auth.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerSuccess() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Alice");
        req.setEmail("alice@exam.com");
        req.setPassword("secret123");
        req.setRole("STUDENT");

        User saved = new User("Alice", "alice@exam.com", "hashed", "STUDENT");
        saved.setId(1L);

        when(userRepository.existsByEmail("alice@exam.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenReturn(saved);
        when(jwtUtil.generateToken(1L, "Alice", "alice@exam.com", "STUDENT")).thenReturn("jwt-token");

        AuthResponse res = authService.register(req);

        assertEquals("jwt-token", res.getToken());
        assertEquals("STUDENT", res.getRole());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void loginWrongPasswordThrowsError() {
        LoginRequest req = new LoginRequest();
        req.setEmail("student@exam.com");
        req.setPassword("wrong");

        User user = new User("Student", "student@exam.com", "hashed", "STUDENT");
        when(userRepository.findByEmail("student@exam.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> authService.login(req));
    }
}
