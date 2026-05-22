package com.wordking.dto;

import java.util.List;

public record CharacterDetailDto(
    Long wordId,
    String chinese,
    String pinyin,
    String english,
    List<ComponentDto> components,
    int strokeCount,
    String strokeOrder,
    String radical,
    String exampleCn,
    String exampleEn
) {
    public record ComponentDto(String chinese, String pinyin, String english) {}
}
