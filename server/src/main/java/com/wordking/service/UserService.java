package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.*;
import com.wordking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final StudySettingsRepository settingsRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final BadgeRepository badgeRepository;
    private final UserNoteRepository noteRepository;
    private final PlacementTestRepository placementTestRepository;
    private final UserProgressRepository progressRepository;
    private final DailyStatsRepository dailyStatsRepository;
    private final WeeklyReportRepository weeklyReportRepository;

    public UserDto getProfile(Long userId) {
        User u = userRepository.findById(userId).orElseThrow();
        return new UserDto(u.getId(), u.getEmail(), u.getDisplayName(),
                u.getNativeLanguage(), u.getLevel(), u.getAvatarUrl(), u.getCreatedAt());
    }

    @Transactional
    public UserDto updateProfile(Long userId, UpdateUserRequest req) {
        User u = userRepository.findById(userId).orElseThrow();
        if (req.displayName() != null) u.setDisplayName(req.displayName());
        if (req.nativeLanguage() != null) u.setNativeLanguage(req.nativeLanguage());
        if (req.level() != null) u.setLevel(req.level());
        u.setUpdatedAt(Instant.now());
        return toDto(userRepository.save(u));
    }

    public UserSettingsDto getSettings(Long userId) {
        User u = userRepository.findById(userId).orElseThrow();
        StudySettings s = settingsRepository.findByUserId(userId)
                .orElseGet(() -> StudySettings.builder().userId(userId).build());
        return new UserSettingsDto(s.getDailyWordGoal(), s.getReminderEnabled(),
                s.getReminderTime() != null ? s.getReminderTime().toString() : "21:00",
                s.getStreakProtection(), s.getSmartReminder(), false, u.getNativeLanguage());
    }

    @Transactional
    public UserSettingsDto updateSettings(Long userId, UpdateSettingsRequest req) {
        StudySettings s = settingsRepository.findByUserId(userId)
                .orElseGet(() -> StudySettings.builder().userId(userId).build());
        if (req.dailyWordGoal() != null) s.setDailyWordGoal(req.dailyWordGoal());
        if (req.studyReminderEnabled() != null) s.setReminderEnabled(req.studyReminderEnabled());
        if (req.studyReminderTime() != null) s.setReminderTime(java.time.LocalTime.parse(req.studyReminderTime()));
        s.setUpdatedAt(Instant.now());
        settingsRepository.save(s);
        User u = userRepository.findById(userId).orElseThrow();
        return new UserSettingsDto(s.getDailyWordGoal(), s.getReminderEnabled(),
                s.getReminderTime() != null ? s.getReminderTime().toString() : "21:00",
                s.getStreakProtection(), s.getSmartReminder(), false, u.getNativeLanguage());
    }

    public List<?> getBadges(Long userId) {
        return userBadgeRepository.findByUserId(userId).stream().map(ub -> {
            Badge b = badgeRepository.findById(ub.getBadgeId()).orElseThrow();
            return new Object() {}; // placeholder
        }).toList();
    }

    public PageResponse<NoteDto> getNotes(Long userId, Long wordId, int page, int size) {
        var result = noteRepository.findByUserId(userId, PageRequest.of(page, size));
        return new PageResponse<>(List.of(), page, size, result.getTotalElements(), result.getTotalPages());
    }

    @Transactional
    public NoteDto createNote(Long userId, NoteRequest req) {
        UserNote note = UserNote.builder()
                .userId(userId).noteableType(req.noteableType() != null ? req.noteableType() : "WORD")
                .noteableId(req.wordId() != null ? req.wordId() : req.noteableId())
                .content(req.content()).createdAt(Instant.now()).updatedAt(Instant.now()).build();
        note = noteRepository.save(note);
        return new NoteDto(note.getId(), note.getNoteableId(), note.getNoteableType(),
                note.getNoteableId(), note.getContent(), note.getCreatedAt(), note.getUpdatedAt());
    }

    @Transactional
    public NoteDto updateNote(Long noteId, NoteRequest req) {
        UserNote note = noteRepository.findById(noteId).orElseThrow();
        note.setContent(req.content());
        note.setUpdatedAt(Instant.now());
        note = noteRepository.save(note);
        return new NoteDto(note.getId(), note.getNoteableId(), note.getNoteableType(),
                note.getNoteableId(), note.getContent(), note.getCreatedAt(), note.getUpdatedAt());
    }

    @Transactional
    public void deleteNote(Long noteId) {
        noteRepository.deleteById(noteId);
    }

    public PlacementResultDto submitPlacementTest(Long userId, PlacementAnswerRequest req) {
        return new PlacementResultDto("HSK2", 0.85, java.util.Map.of(), 20);
    }

    public DetailedStatsDto getDetailedStats(Long userId) {
        long seen = progressRepository.countByUserId(userId);
        long learned = progressRepository.countByUserIdAndFamiliarityGreaterThanEqual(userId, 3);
        long mastered = progressRepository.countByUserIdAndFamiliarityGreaterThanEqual(userId, 5);
        int streak = settingsRepository.findByUserId(userId).map(StudySettings::getCurrentStreak).orElse(0);
        return new DetailedStatsDto(seen, learned, mastered, streak, 0, 0, 0, 0, 0, 0, 0);
    }

    public WeeklyReportDto getWeeklyReport(Long userId) {
        return weeklyReportRepository.findTopByUserIdOrderByWeekStartDesc(userId)
                .map(r -> {
                    int goal = 0;
                    try { goal = Integer.parseInt(r.getSuggestedGoal()); } catch (Exception ignored) {}
                    return new WeeklyReportDto(r.getWeekStart().toString(), r.getWeekEnd().toString(),
                        r.getStudyDays(), r.getWordsLearned(), r.getWordsMastered(),
                        r.getWeakestSkill(), r.getBestSkill(), List.of(), goal);
                })
                .orElse(new WeeklyReportDto("", "", 0, 0, 0, "", "", List.of(), 0));
    }

    private UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getEmail(), u.getDisplayName(),
                u.getNativeLanguage(), u.getLevel(), u.getAvatarUrl(), u.getCreatedAt());
    }
}
