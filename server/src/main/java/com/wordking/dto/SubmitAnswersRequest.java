package com.wordking.dto;

import java.util.List;

public record SubmitAnswersRequest(List<AnswerDto> answers) {
    public record AnswerDto(int index, String selectedOptionId, long timeSpentMs) {}
}
