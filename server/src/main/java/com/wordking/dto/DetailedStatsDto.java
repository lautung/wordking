package com.wordking.dto;

public record DetailedStatsDto(
    long seen,
    long learned,
    long mastered,
    int streak,
    double accuracy,
    double dictationAccuracy,
    double toneAccuracy,
    double writingAccuracy,
    int listeningMinutes,
    long weakWords,
    long dueTomorrow
) {}
