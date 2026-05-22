package com.wordking.dto;

import java.util.List;

public record ListenTrackDto(
    String playlistId,
    String playbackRule,
    List<TrackDto> tracks
) {
    public record TrackDto(
        Long wordId,
        String chinese,
        String pinyin,
        String english,
        String audioUrl,
        String exampleCn,
        String exampleEn,
        String exampleAudioUrl,
        List<SequenceDto> sequence
    ) {
        public record SequenceDto(int order, String type, String text, String audioUrl) {}
    }
}
