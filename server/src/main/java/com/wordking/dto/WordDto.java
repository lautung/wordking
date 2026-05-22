package com.wordking.dto;

import java.time.Instant;

public record WordDto(
    Long id,
    String chinese,
    String traditional,
    String pinyin,
    String english,
    String level,
    String category,
    String audioUrl,
    String exampleCn,
    String exampleEn,
    String[] tags,
    String[] characters,
    String difficulty,
    Instant createdAt
) {}
