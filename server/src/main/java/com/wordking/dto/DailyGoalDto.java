package com.wordking.dto;

public record DailyGoalDto(
    int dailyWordGoal,
    int todayLearned,
    int todayReviewed,
    int todayNewWords,
    boolean completed,
    double progressPercent
) {}
