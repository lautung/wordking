package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.User;
import com.wordking.repository.UserRepository;
import com.wordking.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = User.builder()
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password()))
                .displayName(req.displayName())
                .nativeLanguage(req.nativeLanguage() != null ? req.nativeLanguage() : "en")
                .level(req.level() != null ? req.level() : "BEGINNER")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        user = userRepository.save(user);
        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        return buildAuthResponse(user);
    }

    public AuthResponse refresh(RefreshTokenRequest req) {
        // Simplified: treat refreshToken as a JWT for MVP
        if (!jwtUtil.validateToken(req.refreshToken())) {
            throw new IllegalArgumentException("Invalid refresh token");
        }
        Long userId = jwtUtil.extractUserId(req.refreshToken());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return buildAuthResponse(user);
    }

    public void forgotPassword(ForgotPasswordRequest req) {
        // Always return success to prevent email enumeration
    }

    public void resetPassword(ResetPasswordRequest req) {
        // MVP placeholder
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        return new AuthResponse(
                token,
                token, // MVP: refresh token same as access token
                jwtUtil.getExpirationMs() / 1000,
                new UserDto(user.getId(), user.getEmail(), user.getDisplayName(),
                        user.getNativeLanguage(), user.getLevel(), user.getAvatarUrl(), user.getCreatedAt())
        );
    }
}
