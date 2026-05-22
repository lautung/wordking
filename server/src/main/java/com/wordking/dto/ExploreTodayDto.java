package com.wordking.dto;

import java.util.List;

public record ExploreTodayDto(
    Long id,
    String date,
    String title,
    String content,
    String contentCn,
    List<WordDto> words,
    String imageUrl
) {}
