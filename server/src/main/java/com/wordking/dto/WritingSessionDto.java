package com.wordking.dto;

import java.time.Instant;

public record WritingSessionDto(
    Long id,
    Long wordId,
    String mode,
    double accuracy,
    double similarityScore,
    long timeSpentMs,
    Instant practicedAt
) {}
