package com.wordking.dto;

import java.time.Instant;

public record LearningPlanDto(
    Long id,
    Long userId,
    String level,
    int totalWords,
    int learnedWords,
    int dailyWordGoal,
    Instant startDate,
    Instant targetDate,
    int daysRemaining,
    String status,
    double progressPercent
) {}
