package com.wordking.dto;

import java.util.List;

public record AnswerResultDto(
    String sessionId,
    int totalQuestions,
    int correctCount,
    double accuracy,
    int timeSpentSeconds,
    List<AnswerDetailDto> details
) {
    public record AnswerDetailDto(
        int index,
        boolean correct,
        String selectedOptionId,
        String correctOptionId,
        Long wordId
    ) {}
}
