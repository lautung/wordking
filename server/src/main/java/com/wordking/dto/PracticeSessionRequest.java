package com.wordking.dto;

import java.util.List;

public record PracticeSessionRequest(
    String type,
    String mode,
    List<Long> wordIds,
    Integer count
) {}
