package com.wordking.dto;

import java.time.Instant;
import java.util.List;

public record ChatResponseDto(
    MessageDto userMessage,
    AssistantMessageDto assistantMessage
) {
    public record MessageDto(Long id, String role, String content, Instant createdAt) {}
    public record AssistantMessageDto(
        Long id,
        String role,
        String content,
        List<CorrectionDto> corrections,
        Instant createdAt
    ) {
        public record CorrectionDto(String original, String suggestion, boolean correct, String pinyin) {}
    }
}
