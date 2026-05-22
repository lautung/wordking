package com.wordking.dto;

public record CoachDto(
    String id,
    String name,
    String description,
    String iconUrl,
    String mode,
    Long scenarioId
) {}
