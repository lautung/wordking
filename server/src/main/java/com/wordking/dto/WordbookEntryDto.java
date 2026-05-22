package com.wordking.dto;

import java.time.Instant;

public record WordbookEntryDto(
    Long id,
    Long wordId,
    String chinese,
    String pinyin,
    String english,
    int familiarity,
    Instant addedAt,
    String source
) {}
