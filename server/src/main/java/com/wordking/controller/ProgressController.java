package com.wordking.controller;

import com.wordking.dto.*;
import com.wordking.service.ProgressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressService progressService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDto> dashboard(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(progressService.getDashboard(userId));
    }

    @GetMapping("/words")
    public ResponseEntity<PageResponse<UserProgressDto>> words(
            @AuthenticationPrincipal Long userId,
            @RequestParam(required = false) Integer familiarity,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean isFavorite,
            @RequestParam(required = false) Boolean isWeak,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(progressService.getWords(userId, familiarity, status, isFavorite, isWeak, page, size));
    }

    @PutMapping("/words/{wordId}")
    public ResponseEntity<UserProgressDto> updateProgress(@AuthenticationPrincipal Long userId,
                                                          @PathVariable Long wordId,
                                                          @Valid @RequestBody UpdateProgressRequest req) {
        return ResponseEntity.ok(progressService.updateProgress(userId, wordId, req));
    }

    @PostMapping("/words/{wordId}/bookmark")
    public ResponseEntity<Void> bookmark(@AuthenticationPrincipal Long userId, @PathVariable Long wordId) {
        progressService.toggleBookmark(userId, wordId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/streak")
    public ResponseEntity<StreakDto> streak(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(progressService.getStreak(userId));
    }

    @GetMapping("/calendar")
    public ResponseEntity<CalendarDto> calendar(@AuthenticationPrincipal Long userId,
                                                 @RequestParam int year, @RequestParam int month) {
        return ResponseEntity.ok(progressService.getCalendar(userId, year, month));
    }
}
