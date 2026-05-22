package com.wordking.dto;

import java.time.Instant;
import java.util.List;

public record ChatSessionDto(
    Long id,
    Long userId,
    String mode,
    Long scenarioId,
    String coachId,
    Instant startedAt,
    Instant endedAt,
    List<ChatMessageDto> messages
) {
    public record ChatMessageDto(
        Long id,
        String role,
        String content,
        Instant createdAt
    ) {}
}
