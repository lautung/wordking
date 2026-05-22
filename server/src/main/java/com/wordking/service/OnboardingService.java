package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.LearningPlan;
import com.wordking.model.StudySettings;
import com.wordking.model.User;
import com.wordking.model.Wordbook;
import com.wordking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OnboardingService {

    private final UserRepository userRepository;
    private final StudySettingsRepository studySettingsRepository;
    private final LearningPlanRepository learningPlanRepository;
    private final WordbookRepository wordbookRepository;

    @Transactional
    public UserDto saveLevel(Long userId, OnboardingLevelRequest req) {
        User user = userRepository.findById(userId).orElseThrow();
        user.setLevel(req.level());
        user.setUpdatedAt(Instant.now());
        user = userRepository.save(user);
        return new UserDto(user.getId(), user.getEmail(), user.getDisplayName(),
                user.getNativeLanguage(), user.getLevel(), user.getAvatarUrl(), user.getCreatedAt());
    }

    public List<String> getGoals() {
        return List.of("DAILY_CHINESE", "HSK", "TRAVEL_CHINESE", "CHARACTERS_WRITING", "CULTURE_IDIOMS");
    }

    @Transactional
    public UserDto saveGoals(Long userId, OnboardingGoalsRequest req) {
        // Goals stored as metadata — for MVP just acknowledge
        return userRepository.findById(userId).map(u ->
                new UserDto(u.getId(), u.getEmail(), u.getDisplayName(),
                        u.getNativeLanguage(), u.getLevel(), u.getAvatarUrl(), u.getCreatedAt())
        ).orElseThrow();
    }

    @Transactional
    public LearningPlanDto selectWordbook(Long userId, OnboardingWordbookRequest req) {
        Wordbook wb = wordbookRepository.findById(req.wordbookId()).orElseThrow();
        // Deactivate existing plans
        learningPlanRepository.findByUserIdAndIsActiveTrue(userId).ifPresent(p -> {
            p.setIsActive(false);
            learningPlanRepository.save(p);
        });
        LearningPlan plan = LearningPlan.builder()
                .userId(userId)
                .planName(wb.getName())
                .hskLevel("HSK1")
                .totalWords(500)
                .wordsCompleted(0)
                .dailyGoal(20)
                .startedAt(Instant.now())
                .isActive(true)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        plan = learningPlanRepository.save(plan);
        return toPlanDto(plan);
    }

    @Transactional
    public UserSettingsDto saveDailyGoal(Long userId, DailyGoalRequest req) {
        StudySettings settings = studySettingsRepository.findByUserId(userId)
                .orElseGet(() -> StudySettings.builder().userId(userId).build());
        settings.setDailyWordGoal(req.dailyWordGoal());
        settings.setUpdatedAt(Instant.now());
        studySettingsRepository.save(settings);
        return toSettingsDto(settings, userRepository.findById(userId).orElseThrow());
    }

    @Transactional
    public UserSettingsDto saveReminder(Long userId, ReminderRequest req) {
        StudySettings settings = studySettingsRepository.findByUserId(userId)
                .orElseGet(() -> StudySettings.builder().userId(userId).build());
        settings.setReminderEnabled(req.enabled());
        if (req.time() != null) {
            settings.setReminderTime(java.time.LocalTime.parse(req.time()));
        }
        settings.setSmartReminder(req.smartReminderEnabled());
        settings.setStreakProtection(req.streakProtectionEnabled());
        settings.setUpdatedAt(Instant.now());
        studySettingsRepository.save(settings);
        return toSettingsDto(settings, userRepository.findById(userId).orElseThrow());
    }

    public void completeOnboarding(Long userId) {
        // Mark onboarding complete — for MVP, this is a no-op
    }

    private LearningPlanDto toPlanDto(LearningPlan plan) {
        int daysRemaining = plan.getDeadline() != null ?
                (int) java.time.temporal.ChronoUnit.DAYS.between(Instant.now(), plan.getDeadline()) : 0;
        double progress = plan.getTotalWords() > 0 ?
                (plan.getWordsCompleted() * 100.0 / plan.getTotalWords()) : 0;
        return new LearningPlanDto(plan.getId(), plan.getUserId(), plan.getHskLevel(),
                plan.getTotalWords(), plan.getWordsCompleted(), plan.getDailyGoal(),
                plan.getStartedAt(), plan.getDeadline(), daysRemaining, "ACTIVE", progress);
    }

    private UserSettingsDto toSettingsDto(StudySettings s, User u) {
        return new UserSettingsDto(s.getDailyWordGoal(), s.getReminderEnabled(),
                s.getReminderTime() != null ? s.getReminderTime().toString() : "21:00",
                s.getStreakProtection(), s.getSmartReminder(), false, u.getNativeLanguage());
    }
}
