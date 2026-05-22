package com.wordking.dto;

import jakarta.validation.constraints.NotBlank;

public record NoteRequest(
    Long wordId,
    String noteableType,
    Long noteableId,
    @NotBlank String content
) {}
