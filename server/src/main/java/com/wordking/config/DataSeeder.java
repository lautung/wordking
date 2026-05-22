package com.wordking.config;

import com.wordking.model.User;
import com.wordking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin@wordking.com").isEmpty()) {
            User admin = User.builder()
                    .email("admin@wordking.com")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .displayName("Admin")
                    .nativeLanguage("en")
                    .level("ADVANCED")
                    .role("ADMIN")
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();
            userRepository.save(admin);
            System.out.println(">>> Seeded admin user: admin@wordking.com / admin123");
        }
    }
}
