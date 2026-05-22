package com.wordking.dto;

import jakarta.validation.constraints.NotBlank;

public record OnboardingLevelRequest(
    @NotBlank String level,
    String selfAssessment
) {}
