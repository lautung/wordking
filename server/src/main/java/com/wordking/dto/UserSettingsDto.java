package com.wordking.dto;

public record UserSettingsDto(
    int dailyWordGoal,
    boolean studyReminderEnabled,
    String studyReminderTime,
    boolean streakProtectionEnabled,
    boolean smartReminderEnabled,
    boolean darkMode,
    String nativeLanguage
) {}
