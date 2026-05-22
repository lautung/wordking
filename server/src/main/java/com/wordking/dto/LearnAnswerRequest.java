package com.wordking.dto;

public record LearnAnswerRequest(
    int step,
    boolean correct,
    long timeSpentMs,
    String rating
) {}
