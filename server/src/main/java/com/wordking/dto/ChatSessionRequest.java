package com.wordking.dto;

public record ChatSessionRequest(
    String mode,
    Long scenarioId,
    String coachId
) {}
