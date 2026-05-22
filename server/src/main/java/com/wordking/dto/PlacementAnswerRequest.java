package com.wordking.dto;

import java.util.List;

public record PlacementAnswerRequest(List<PlacementAnswerDto> answers) {
    public record PlacementAnswerDto(Long questionId, String selectedOptionId) {}
}
