package com.wordking.dto;

public record WritingSessionRequest(
    Long wordId,
    String mode,
    int strokesCorrect,
    int strokesTotal,
    long timeSpentMs,
    boolean traceCompleted,
    boolean checkPassed,
    Double similarityScore
) {}
