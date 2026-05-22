package com.wordking.dto;

public record IdiomDto(
    Long id,
    String chinese,
    String pinyin,
    String meaning,
    String meaningCn,
    String exampleCn,
    String exampleEn,
    String story,
    String difficulty,
    String category
) {}
