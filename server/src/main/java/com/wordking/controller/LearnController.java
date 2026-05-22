package com.wordking.controller;

import com.wordking.dto.LearnAnswerRequest;
import com.wordking.dto.LearnSessionRequest;
import com.wordking.dto.PracticeSessionDto;
import com.wordking.service.LearnService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/learn")
@RequiredArgsConstructor
public class LearnController {

    private final LearnService learnService;

    @PostMapping("/sessions")
    public ResponseEntity<PracticeSessionDto> startSession(@AuthenticationPrincipal Long userId,
                                                           @Valid @RequestBody LearnSessionRequest req) {
        return ResponseEntity.status(201).body(learnService.startSession(userId, req));
    }

    @PostMapping("/sessions/{sessionId}/words/{wordId}/answer")
    public ResponseEntity<Void> submitAnswer(@AuthenticationPrincipal Long userId,
                                             @PathVariable Long wordId,
                                             @Valid @RequestBody LearnAnswerRequest req) {
        learnService.submitAnswer(userId, wordId, req);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/sessions/{sessionId}/complete")
    public ResponseEntity<Map<String, Object>> complete(@AuthenticationPrincipal Long userId,
                                                        @PathVariable String sessionId) {
        learnService.completeSession(userId, sessionId);
        return ResponseEntity.ok(Map.of("completed", true));
    }
}
