package com.wordking.dto;

public record WordbookSummaryDto(
    Long id,
    String name,
    String description,
    int wordCount,
    String level,
    String iconUrl,
    long popularity
) {}
