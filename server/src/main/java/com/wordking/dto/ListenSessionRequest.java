package com.wordking.dto;

import java.util.List;

public record ListenSessionRequest(
    String playlistId,
    List<Long> wordsPlayed,
    int durationSeconds
) {}
