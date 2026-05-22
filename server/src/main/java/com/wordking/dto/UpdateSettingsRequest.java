package com.wordking.dto;

public record UpdateSettingsRequest(
    Integer dailyWordGoal,
    Boolean studyReminderEnabled,
    String studyReminderTime,
    Boolean darkMode
) {}
