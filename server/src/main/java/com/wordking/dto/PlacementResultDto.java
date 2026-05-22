package com.wordking.dto;

import java.util.Map;

public record PlacementResultDto(
    String resultLevel,
    double confidence,
    Map<String, Double> details,
    int recommendedDailyGoal
) {}
