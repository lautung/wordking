package com.wordking.controller;

import com.wordking.dto.*;
import com.wordking.service.PracticeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/practice")
@RequiredArgsConstructor
public class PracticeController {

    private final PracticeService practiceService;

    @GetMapping("/summary")
    public ResponseEntity<?> summary(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(practiceService.getSummary(userId));
    }

    @PostMapping("/sessions")
    public ResponseEntity<PracticeSessionDto> startSession(@AuthenticationPrincipal Long userId,
                                                           @Valid @RequestBody PracticeSessionRequest req) {
        return ResponseEntity.status(201).body(practiceService.startSession(userId, req));
    }

    @GetMapping("/sessions/{sessionId}/questions")
    public ResponseEntity<List<QuestionDto>> questions(@PathVariable String sessionId) {
        return ResponseEntity.ok(practiceService.getQuestions(sessionId));
    }

    @PostMapping("/sessions/{sessionId}/answers")
    public ResponseEntity<AnswerResultDto> answers(@AuthenticationPrincipal Long userId,
                                                    @PathVariable String sessionId,
                                                    @Valid @RequestBody SubmitAnswersRequest req) {
        return ResponseEntity.ok(practiceService.submitAnswers(userId, sessionId, req));
    }

    @PostMapping("/sessions/{sessionId}/complete")
    public ResponseEntity<Map<String, Object>> complete(@PathVariable String sessionId) {
        practiceService.completeSession(sessionId);
        return ResponseEntity.ok(Map.of("completed", true));
    }
}
