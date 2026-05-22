package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.StudySettings;
import com.wordking.repository.DailyStatsRepository;
import com.wordking.repository.StudySettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final StudySettingsRepository settingsRepository;
    private final DailyStatsRepository dailyStatsRepository;

    public DailyGoalDto getDailyGoal(Long userId) {
        StudySettings s = settingsRepository.findByUserId(userId)
                .orElseGet(() -> StudySettings.builder().userId(userId).dailyWordGoal(20).build());
        var todayStats = dailyStatsRepository.findByUserIdAndStatDate(userId, LocalDate.now());
        int learned = todayStats.map(ds -> ds.getWordsLearned()).orElse(0);
        int reviewed = todayStats.map(ds -> ds.getWordsReviewed()).orElse(0);
        double progress = s.getDailyWordGoal() > 0 ? (learned + reviewed) * 100.0 / s.getDailyWordGoal() : 0;
        return new DailyGoalDto(s.getDailyWordGoal(), learned, reviewed, learned,
                progress >= 100, Math.min(100, progress));
    }

    @Transactional
    public DailyGoalDto updateDailyGoal(Long userId, DailyGoalRequest req) {
        StudySettings s = settingsRepository.findByUserId(userId)
                .orElseGet(() -> StudySettings.builder().userId(userId).build());
        s.setDailyWordGoal(req.dailyWordGoal());
        settingsRepository.save(s);
        return getDailyGoal(userId);
    }

    public ReminderSettingsDto getReminders(Long userId) {
        StudySettings s = settingsRepository.findByUserId(userId)
                .orElseGet(() -> StudySettings.builder().userId(userId).build());
        return new ReminderSettingsDto(s.getReminderEnabled(),
                s.getReminderTime() != null ? s.getReminderTime().toString() : "21:00",
                "FIXED", s.getStreakProtection(), s.getSmartReminder(), 3, "22:00", "07:00", null);
    }

    @Transactional
    public ReminderSettingsDto updateReminders(Long userId, ReminderRequest req) {
        StudySettings s = settingsRepository.findByUserId(userId)
                .orElseGet(() -> StudySettings.builder().userId(userId).build());
        s.setReminderEnabled(req.enabled());
        if (req.time() != null) s.setReminderTime(java.time.LocalTime.parse(req.time()));
        s.setStreakProtection(req.streakProtectionEnabled());
        s.setSmartReminder(req.smartReminderEnabled());
        settingsRepository.save(s);
        return new ReminderSettingsDto(s.getReminderEnabled(),
                s.getReminderTime() != null ? s.getReminderTime().toString() : "21:00",
                req.reminderType() != null ? req.reminderType() : "FIXED",
                s.getStreakProtection(), s.getSmartReminder(), 3,
                req.quietStart(), req.quietEnd(), req.daysOfWeek());
    }
}
