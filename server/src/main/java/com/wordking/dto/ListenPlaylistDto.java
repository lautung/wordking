package com.wordking.dto;

public record ListenPlaylistDto(
    String id,
    String name,
    String description,
    int wordCount,
    int estimatedMinutes,
    String iconUrl
) {}
