package com.wordking.dto;

import java.util.List;

public record WeeklyReportDto(
    String weekStart,
    String weekEnd,
    int studyDays,
    int wordsLearned,
    int wordsMastered,
    String weakestSkill,
    String bestSkill,
    List<Long> hardestWords,
    int suggestedGoal
) {}
