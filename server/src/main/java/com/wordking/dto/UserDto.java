package com.wordking.dto;

import java.time.Instant;

public record UserDto(
    Long id,
    String email,
    String displayName,
    String nativeLanguage,
    String level,
    String avatarUrl,
    Instant createdAt
) {}
