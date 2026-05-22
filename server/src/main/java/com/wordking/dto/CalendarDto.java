package com.wordking.dto;

import java.util.List;

public record CalendarDto(
    int year,
    int month,
    List<CalendarDayDto> days
) {
    public record CalendarDayDto(
        String date,
        int wordsLearned,
        int wordsReviewed,
        boolean studied
    ) {}
}
