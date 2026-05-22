package com.wordking.dto;

public record UpdateUserRequest(
    String displayName,
    String nativeLanguage,
    String level
) {}
