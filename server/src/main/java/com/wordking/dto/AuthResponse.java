package com.wordking.dto;

public record AuthResponse(
    String token,
    String refreshToken,
    long expiresIn,
    UserDto user
) {}
