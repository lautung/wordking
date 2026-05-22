package com.wordking.dto;

public record ListenSettingsRequest(
    Integer repeatCount,
    Double playbackSpeed,
    Boolean autoNext,
    Boolean backgroundPlay,
    String orderBefore
) {}
