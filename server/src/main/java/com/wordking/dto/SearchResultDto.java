package com.wordking.dto;

public record SearchResultDto(
    String type,
    Long id,
    String chinese,
    String pinyin,
    String english,
    String level,
    String matchField,
    boolean inUserWordbook,
    int familiarity
) {}
