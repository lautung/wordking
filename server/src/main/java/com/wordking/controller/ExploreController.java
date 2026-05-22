package com.wordking.controller;

import com.wordking.dto.*;
import com.wordking.service.ExploreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/explore")
@RequiredArgsConstructor
public class ExploreController {

    private final ExploreService exploreService;

    @GetMapping("/today")
    public ResponseEntity<ExploreTodayDto> today() {
        return ResponseEntity.ok(exploreService.getToday());
    }

    @GetMapping("/wordbooks")
    public ResponseEntity<List<WordbookSummaryDto>> wordbooks() {
        return ResponseEntity.ok(exploreService.getWordbooks());
    }

    @GetMapping("/readings")
    public ResponseEntity<PageResponse<Object>> readings(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(exploreService.getReadings(type, page, size));
    }

    @GetMapping("/dialogues")
    public ResponseEntity<PageResponse<Object>> dialogues(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(exploreService.getDialogues(page, size));
    }
}
