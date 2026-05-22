package com.wordking.dto;

public record ScenarioDto(
    Long id,
    String title,
    String description,
    String difficulty,
    String iconUrl
) {}
