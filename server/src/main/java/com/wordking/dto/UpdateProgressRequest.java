package com.wordking.dto;

public record UpdateProgressRequest(
    Integer familiarity,
    Boolean correct
) {}
