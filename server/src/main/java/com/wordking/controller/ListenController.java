package com.wordking.controller;

import com.wordking.dto.*;
import com.wordking.service.ListenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listen")
@RequiredArgsConstructor
public class ListenController {

    private final ListenService listenService;

    @GetMapping("/playlists")
    public ResponseEntity<List<ListenPlaylistDto>> playlists(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(listenService.getPlaylists(userId));
    }

    @GetMapping("/playlists/{id}/tracks")
    public ResponseEntity<ListenTrackDto> tracks(@AuthenticationPrincipal Long userId, @PathVariable String id) {
        return ResponseEntity.ok(listenService.getTracks(userId, id));
    }

    @PostMapping("/sessions")
    public ResponseEntity<Void> logSession(@AuthenticationPrincipal Long userId,
                                            @Valid @RequestBody ListenSessionRequest req) {
        listenService.logSession(userId, req);
        return ResponseEntity.status(201).build();
    }

    @PutMapping("/settings")
    public ResponseEntity<Void> updateSettings(@AuthenticationPrincipal Long userId,
                                                @Valid @RequestBody ListenSettingsRequest req) {
        listenService.updateSettings(userId, req);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<ListenStatsDto> stats(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(listenService.getStats(userId));
    }
}
