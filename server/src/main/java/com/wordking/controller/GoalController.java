package com.wordking.controller;

import com.wordking.dto.*;
import com.wordking.service.GoalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;

    @GetMapping("/daily")
    public ResponseEntity<DailyGoalDto> getDaily(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(goalService.getDailyGoal(userId));
    }

    @PutMapping("/daily")
    public ResponseEntity<DailyGoalDto> updateDaily(@AuthenticationPrincipal Long userId,
                                                     @Valid @RequestBody DailyGoalRequest req) {
        return ResponseEntity.ok(goalService.updateDailyGoal(userId, req));
    }

    @GetMapping("/reminders")
    public ResponseEntity<ReminderSettingsDto> getReminders(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(goalService.getReminders(userId));
    }

    @PutMapping("/reminders")
    public ResponseEntity<ReminderSettingsDto> updateReminders(@AuthenticationPrincipal Long userId,
                                                                @Valid @RequestBody ReminderRequest req) {
        return ResponseEntity.ok(goalService.updateReminders(userId, req));
    }
}
