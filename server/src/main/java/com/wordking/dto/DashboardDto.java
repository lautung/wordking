package com.wordking.dto;

public record DashboardDto(
    long seen,
    long learned,
    long mastered,
    int streak,
    int todayLearned,
    int todayReviewed,
    int todayGoal
) {}
