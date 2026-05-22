package com.wordking.dto;

public record ReminderRequest(
    boolean enabled,
    String time,
    String reminderType,
    boolean streakProtectionEnabled,
    boolean smartReminderEnabled,
    String quietStart,
    String quietEnd,
    String[] daysOfWeek
) {}
