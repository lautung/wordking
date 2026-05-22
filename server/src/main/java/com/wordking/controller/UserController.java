package com.wordking.controller;

import com.wordking.dto.*;
import com.wordking.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserDto> profile(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(userService.getProfile(userId));
    }

    @PutMapping("/me")
    public ResponseEntity<UserDto> updateProfile(@AuthenticationPrincipal Long userId,
                                                  @Valid @RequestBody UpdateUserRequest req) {
        return ResponseEntity.ok(userService.updateProfile(userId, req));
    }

    @GetMapping("/me/settings")
    public ResponseEntity<UserSettingsDto> settings(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(userService.getSettings(userId));
    }

    @PutMapping("/me/settings")
    public ResponseEntity<UserSettingsDto> updateSettings(@AuthenticationPrincipal Long userId,
                                                          @Valid @RequestBody UpdateSettingsRequest req) {
        return ResponseEntity.ok(userService.updateSettings(userId, req));
    }

    @GetMapping("/me/badges")
    public ResponseEntity<List<?>> badges(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(userService.getBadges(userId));
    }

    @GetMapping("/me/notes")
    public ResponseEntity<PageResponse<NoteDto>> notes(@AuthenticationPrincipal Long userId,
                                                        @RequestParam(required = false) Long wordId,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(userService.getNotes(userId, wordId, page, size));
    }

    @PostMapping("/me/notes")
    public ResponseEntity<NoteDto> createNote(@AuthenticationPrincipal Long userId,
                                               @Valid @RequestBody NoteRequest req) {
        return ResponseEntity.status(201).body(userService.createNote(userId, req));
    }

    @PutMapping("/me/notes/{id}")
    public ResponseEntity<NoteDto> updateNote(@PathVariable Long id, @Valid @RequestBody NoteRequest req) {
        return ResponseEntity.ok(userService.updateNote(id, req));
    }

    @DeleteMapping("/me/notes/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
        userService.deleteNote(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/me/placement-test")
    public ResponseEntity<PlacementResultDto> placementTest(@AuthenticationPrincipal Long userId,
                                                             @Valid @RequestBody PlacementAnswerRequest req) {
        return ResponseEntity.ok(userService.submitPlacementTest(userId, req));
    }

    @GetMapping("/me/stats/detailed")
    public ResponseEntity<DetailedStatsDto> detailedStats(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(userService.getDetailedStats(userId));
    }

    @GetMapping("/me/weekly-report")
    public ResponseEntity<WeeklyReportDto> weeklyReport(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(userService.getWeeklyReport(userId));
    }
}
