package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.DailyStats;
import com.wordking.model.StudySettings;
import com.wordking.model.UserProgress;
import com.wordking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProgressService {

    private final UserProgressRepository progressRepository;
    private final StudySettingsRepository settingsRepository;
    private final DailyStatsRepository dailyStatsRepository;
    private final UserRepository userRepository;

    public DashboardDto getDashboard(Long userId) {
        long seen = progressRepository.countByUserId(userId);
        long learned = progressRepository.countByUserIdAndFamiliarityGreaterThanEqual(userId, 3);
        long mastered = progressRepository.countByUserIdAndFamiliarityGreaterThanEqual(userId, 5);
        int streak = settingsRepository.findByUserId(userId)
                .map(StudySettings::getCurrentStreak).orElse(0);
        LocalDate today = LocalDate.now();
        Optional<DailyStats> todayStats = dailyStatsRepository.findByUserIdAndStatDate(userId, today);
        int todayLearned = todayStats.map(DailyStats::getWordsLearned).orElse(0);
        int todayReviewed = todayStats.map(DailyStats::getWordsReviewed).orElse(0);
        int todayGoal = settingsRepository.findByUserId(userId)
                .map(StudySettings::getDailyWordGoal).orElse(20);
        return new DashboardDto(seen, learned, mastered, streak, todayLearned, todayReviewed, todayGoal);
    }

    public PageResponse<UserProgressDto> getWords(Long userId, Integer familiarity, String status,
                                                   Boolean isFavorite, Boolean isWeak, int page, int size) {
        Page<UserProgress> result;
        PageRequest pageable = PageRequest.of(page, size);
        if (Boolean.TRUE.equals(isFavorite)) {
            result = progressRepository.findByUserIdAndIsFavoriteTrue(userId, pageable);
        } else if (Boolean.TRUE.equals(isWeak)) {
            result = progressRepository.findByUserIdAndIsWeakTrue(userId, pageable);
        } else if (familiarity != null) {
            result = progressRepository.findByUserIdAndFamiliarityLessThanEqual(userId, familiarity, pageable);
        } else {
            result = progressRepository.findByUserId(userId, pageable);
        }
        return new PageResponse<>(
                result.getContent().stream().map(this::toDto).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages()
        );
    }

    @Transactional
    public UserProgressDto updateProgress(Long userId, Long wordId, UpdateProgressRequest req) {
        UserProgress p = progressRepository.findByUserIdAndWordId(userId, wordId).orElseThrow();
        if (req.correct() != null && req.correct()) {
            p.setCorrectCount(p.getCorrectCount() + 1);
            p.setMemoryScore(Math.min(100, p.getMemoryScore() + 8));
        } else if (req.correct() != null) {
            p.setMemoryScore(Math.max(0, p.getMemoryScore() - 15));
        }
        p.setReviewCount(p.getReviewCount() + 1);
        p.setLastReviewed(Instant.now());
        return toDto(progressRepository.save(p));
    }

    @Transactional
    public void toggleBookmark(Long userId, Long wordId) {
        UserProgress p = progressRepository.findByUserIdAndWordId(userId, wordId).orElseThrow();
        p.setIsFavorite(!p.getIsFavorite());
        progressRepository.save(p);
    }

    public StreakDto getStreak(Long userId) {
        StudySettings s = settingsRepository.findByUserId(userId).orElseThrow();
        return new StreakDto(s.getCurrentStreak(), s.getLongestStreak(),
                s.getLastStreakDate(), null);
    }

    public CalendarDto getCalendar(Long userId, int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        List<DailyStats> stats = dailyStatsRepository.findByUserIdAndStatDateBetweenOrderByStatDateDesc(userId, start, end);
        List<CalendarDto.CalendarDayDto> days = stats.stream()
                .map(s -> new CalendarDto.CalendarDayDto(s.getStatDate().toString(), s.getWordsLearned(), s.getWordsReviewed(), s.getWordsLearned() > 0 || s.getWordsReviewed() > 0))
                .toList();
        return new CalendarDto(year, month, days);
    }

    private UserProgressDto toDto(UserProgress p) {
        return new UserProgressDto(p.getId(), p.getWord().getId(),
                p.getWord().getChinese(), p.getWord().getPinyin(), p.getWord().getEnglish(),
                p.getFamiliarity(), p.getMemoryScore(), p.getIsFavorite(), p.getIsWeak(),
                p.getLastReviewed(), p.getNextReview(), p.getReviewCount(), p.getCorrectCount());
    }
}
