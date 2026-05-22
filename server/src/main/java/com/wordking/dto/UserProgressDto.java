package com.wordking.dto;

import java.time.Instant;

public record UserProgressDto(
    Long id,
    Long wordId,
    String chinese,
    String pinyin,
    String english,
    int familiarity,
    int memoryScore,
    boolean isFavorite,
    boolean isWeak,
    Instant lastReviewed,
    Instant nextReview,
    int reviewCount,
    int correctCount
) {}
