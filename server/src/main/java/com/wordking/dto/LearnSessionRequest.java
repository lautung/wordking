package com.wordking.dto;

public record LearnSessionRequest(
    Long wordbookId,
    int count
) {}
