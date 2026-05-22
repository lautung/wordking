package com.wordking.dto;

public record ReminderSettingsDto(
    boolean enabled,
    String time,
    String reminderType,
    boolean streakProtectionEnabled,
    boolean smartReminderEnabled,
    int streakProtectionTokens,
    String quietStart,
    String quietEnd,
    String[] daysOfWeek
) {}
