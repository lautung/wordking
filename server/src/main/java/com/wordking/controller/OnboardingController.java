package com.wordking.controller;

import com.wordking.dto.*;
import com.wordking.service.OnboardingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/onboarding")
@RequiredArgsConstructor
public class OnboardingController {

    private final OnboardingService onboardingService;

    @PostMapping("/level")
    public ResponseEntity<UserDto> saveLevel(@AuthenticationPrincipal Long userId,
                                             @Valid @RequestBody OnboardingLevelRequest req) {
        return ResponseEntity.ok(onboardingService.saveLevel(userId, req));
    }

    @GetMapping("/goals")
    public ResponseEntity<List<String>> getGoals() {
        return ResponseEntity.ok(onboardingService.getGoals());
    }

    @PostMapping("/goals")
    public ResponseEntity<UserDto> saveGoals(@AuthenticationPrincipal Long userId,
                                             @Valid @RequestBody OnboardingGoalsRequest req) {
        return ResponseEntity.ok(onboardingService.saveGoals(userId, req));
    }

    @PostMapping("/wordbook")
    public ResponseEntity<LearningPlanDto> selectWordbook(@AuthenticationPrincipal Long userId,
                                                          @Valid @RequestBody OnboardingWordbookRequest req) {
        return ResponseEntity.status(201).body(onboardingService.selectWordbook(userId, req));
    }

    @PostMapping("/daily-goal")
    public ResponseEntity<UserSettingsDto> saveDailyGoal(@AuthenticationPrincipal Long userId,
                                                         @Valid @RequestBody DailyGoalRequest req) {
        return ResponseEntity.ok(onboardingService.saveDailyGoal(userId, req));
    }

    @PostMapping("/reminder")
    public ResponseEntity<UserSettingsDto> saveReminder(@AuthenticationPrincipal Long userId,
                                                        @Valid @RequestBody ReminderRequest req) {
        return ResponseEntity.ok(onboardingService.saveReminder(userId, req));
    }

    @PostMapping("/complete")
    public ResponseEntity<Map<String, Object>> complete(@AuthenticationPrincipal Long userId) {
        onboardingService.completeOnboarding(userId);
        return ResponseEntity.ok(Map.of("completed", true, "redirectTo", "/learn"));
    }
}
