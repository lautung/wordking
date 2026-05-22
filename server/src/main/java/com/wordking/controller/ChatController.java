package com.wordking.controller;

import com.wordking.dto.*;
import com.wordking.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/coaches")
    public ResponseEntity<List<CoachDto>> coaches() {
        return ResponseEntity.ok(chatService.getCoaches());
    }

    @PostMapping("/sessions")
    public ResponseEntity<ChatSessionDto> createSession(@AuthenticationPrincipal Long userId,
                                                        @Valid @RequestBody ChatSessionRequest req) {
        return ResponseEntity.status(201).body(chatService.createSession(userId, req));
    }

    @GetMapping("/sessions")
    public ResponseEntity<PageResponse<ChatSessionDto>> listSessions(
            @AuthenticationPrincipal Long userId,
            @RequestParam(required = false) String mode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(chatService.listSessions(userId, mode, page, size));
    }

    @GetMapping("/sessions/{id}")
    public ResponseEntity<ChatSessionDto> getSession(@PathVariable Long id) {
        return ResponseEntity.ok(chatService.getSession(id));
    }

    @PostMapping("/sessions/{id}/messages")
    public ResponseEntity<ChatResponseDto> sendMessage(@AuthenticationPrincipal Long userId,
                                                        @PathVariable Long id,
                                                        @Valid @RequestBody ChatMessageRequest req) {
        return ResponseEntity.status(201).body(chatService.sendMessage(userId, id, req));
    }

    @PutMapping("/sessions/{id}/end")
    public ResponseEntity<Map<String, Object>> endSession(@PathVariable Long id) {
        chatService.endSession(id);
        return ResponseEntity.ok(Map.of("id", id, "endedAt", java.time.Instant.now().toString()));
    }

    @GetMapping("/scenarios")
    public ResponseEntity<PageResponse<ScenarioDto>> scenarios(
            @RequestParam(required = false) String difficulty,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(chatService.getScenarios(difficulty, page, size));
    }
}
