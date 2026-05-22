package com.wordking.dto;

import java.time.LocalDate;

public record StreakDto(
    int currentStreak,
    int longestStreak,
    LocalDate lastStudyDate,
    String streakProtectedUntil
) {}
