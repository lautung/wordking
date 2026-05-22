package com.wordking.dto;

import java.time.Instant;

public record NoteDto(
    Long id,
    Long wordId,
    String noteableType,
    Long noteableId,
    String content,
    Instant createdAt,
    Instant updatedAt
) {}
