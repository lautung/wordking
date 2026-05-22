package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.*;
import com.wordking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ListenService {

    private final ListenPlaylistRepository playlistRepository;
    private final ListenProgressRepository progressRepository;
    private final ListenSettingsRepository settingsRepository;
    private final WordRepository wordRepository;

    public List<ListenPlaylistDto> getPlaylists(Long userId) {
        return List.of(
                new ListenPlaylistDto("today", "Today's Words", "Words from today's learning session", 20, 10, "/icons/today.png"),
                new ListenPlaylistDto("hard", "Hard Words", "Words you find difficult", 35, 18, "/icons/hard.png"),
                new ListenPlaylistDto("favorites", "Favorites", "Your bookmarked words", 15, 8, "/icons/favorites.png"),
                new ListenPlaylistDto("review", "Review Words", "Words due for review", 35, 18, "/icons/review.png"),
                new ListenPlaylistDto("travel", "Travel Chinese", "Essential travel vocabulary", 100, 50, "/icons/travel.png"),
                new ListenPlaylistDto("hsk", "HSK Wordbook", "All words from your HSK wordbook", 300, 150, "/icons/hsk.png"),
                new ListenPlaylistDto("idioms", "Idioms", "Common Chinese idioms", 50, 25, "/icons/idioms.png")
        );
    }

    public ListenTrackDto getTracks(Long userId, String playlistId) {
        List<Word> words = wordRepository.findAll(org.springframework.data.domain.PageRequest.of(0, 5)).getContent();
        List<ListenTrackDto.TrackDto> tracks = words.stream().map(w ->
                new ListenTrackDto.TrackDto(w.getId(), w.getChinese(), w.getPinyin(), w.getEnglish(),
                        w.getAudioUrl(), w.getExampleCn(), w.getExampleEn(), null, List.of(
                        new ListenTrackDto.TrackDto.SequenceDto(1, "ENGLISH", w.getEnglish(), null),
                        new ListenTrackDto.TrackDto.SequenceDto(2, "CHINESE_AUDIO", w.getChinese(), w.getAudioUrl()),
                        new ListenTrackDto.TrackDto.SequenceDto(3, "PINYIN", w.getPinyin(), null),
                        new ListenTrackDto.TrackDto.SequenceDto(4, "EXAMPLE", w.getExampleCn(), null)
                ))).toList();
        return new ListenTrackDto(playlistId, "ENGLISH -> CHINESE_AUDIO -> PINYIN -> EXAMPLE", tracks);
    }

    @Transactional
    public void logSession(Long userId, ListenSessionRequest req) {
        // Log listen session
    }

    @Transactional
    public void updateSettings(Long userId, ListenSettingsRequest req) {
        ListenSettings s = settingsRepository.findByUserId(userId)
                .orElseGet(() -> ListenSettings.builder().userId(userId).build());
        if (req.repeatCount() != null) s.setRepeatCount(req.repeatCount());
        if (req.playbackSpeed() != null) s.setPlaybackSpeed(BigDecimal.valueOf(req.playbackSpeed()));
        if (req.autoNext() != null) s.setAutoNext(req.autoNext());
        if (req.backgroundPlay() != null) s.setBackgroundPlay(req.backgroundPlay());
        s.setUpdatedAt(Instant.now());
        settingsRepository.save(s);
    }

    public ListenStatsDto getStats(Long userId) {
        return new ListenStatsDto(0, 0, 0, 0, 0, 0);
    }
}
