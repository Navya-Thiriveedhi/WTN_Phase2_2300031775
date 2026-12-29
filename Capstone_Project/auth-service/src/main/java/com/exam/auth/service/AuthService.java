package com.exam.auth.service;

import com.exam.auth.dto.AuthResponse;
import com.exam.auth.dto.LoginRequest;
import com.exam.auth.dto.RegisterRequest;
import com.exam.auth.dto.UserDto;
import com.exam.auth.model.User;
import com.exam.auth.repository.UserRepository;
import com.exam.auth.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        // Only allow STUDENT or FACULTY through public registration
        String role = req.getRole() == null ? "STUDENT" : req.getRole().toUpperCase();
        if (!role.equals("STUDENT") && !role.equals("FACULTY")) {
            role = "STUDENT";
        }

        User user = new User(
                req.getFullName().trim(),
                email,
                passwordEncoder.encode(req.getPassword()),
                role
        );
        user = userRepository.save(user);

        String token = jwtUtil.generateToken(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }

    public AuthResponse login(LoginRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }

    public UserDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return new UserDto(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(u -> new UserDto(u.getId(), u.getFullName(), u.getEmail(), u.getRole()))
                .toList();
    }
}
