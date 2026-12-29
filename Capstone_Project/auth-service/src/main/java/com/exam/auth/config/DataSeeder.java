package com.exam.auth.config;

import com.exam.auth.model.User;
import com.exam.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Seeds demo logins for all 3 roles when the app starts
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${demo.admin-password:gBjLYh&!N8x#4Ads}")
    private String adminPassword;

    @Value("${demo.faculty-password:U9^NB$Nw#KE7LZvU}")
    private String facultyPassword;

    @Value("${demo.student-password:uj^Zh!Sk#gMZp79y}")
    private String studentPassword;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUser("System Admin", "admin@exam.com", adminPassword, "ADMIN");
        seedUser("Demo Faculty", "faculty@exam.com", facultyPassword, "FACULTY");
        seedUser("Demo Student", "student@exam.com", studentPassword, "STUDENT");
    }

    private void seedUser(String name, String email, String rawPassword, String role) {
        if (!userRepository.existsByEmail(email)) {
            userRepository.save(new User(name, email, passwordEncoder.encode(rawPassword), role));
        }
    }
}
