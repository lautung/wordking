package com.wordking.controller;

import com.wordking.dto.*;
import com.wordking.service.WritingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/writing")
@RequiredArgsConstructor
public class WritingController {

    private final WritingService writingService;

    @GetMapping("/characters/{wordId}")
    public ResponseEntity<CharacterDetailDto> character(@PathVariable Long wordId) {
        return ResponseEntity.ok(writingService.getCharacter(wordId));
    }

    @PostMapping("/sessions")
    public ResponseEntity<WritingSessionDto> submit(@AuthenticationPrincipal Long userId,
                                                     @Valid @RequestBody WritingSessionRequest req) {
        return ResponseEntity.status(201).body(writingService.submitPractice(userId, req));
    }
}
