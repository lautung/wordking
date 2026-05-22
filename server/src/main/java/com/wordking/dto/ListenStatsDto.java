package com.wordking.dto;

public record ListenStatsDto(
    int totalWordsListened,
    int totalMinutes,
    double completionRate,
    int skipCount,
    int replayCount,
    int favoriteCount
) {}
