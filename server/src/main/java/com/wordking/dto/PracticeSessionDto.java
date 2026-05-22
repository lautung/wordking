package com.wordking.dto;

import java.time.Instant;

public record PracticeSessionDto(
    String sessionId,
    String type,
    String mode,
    int totalWords,
    Instant startedAt
) {}
