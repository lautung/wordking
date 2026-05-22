package com.wordking.dto;

import java.util.List;

public record QuestionDto(
    int index,
    String questionType,
    PromptDto prompt,
    List<OptionDto> options,
    String correctOptionId,
    Long wordId
) {
    public record PromptDto(String audioUrl, String chinese, String english) {}
    public record OptionDto(String id, String chinese, String pinyin, String english) {}
}
