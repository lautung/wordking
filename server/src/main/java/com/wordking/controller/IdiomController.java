package com.wordking.controller;

import com.wordking.dto.*;
import com.wordking.service.IdiomService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/idioms")
@RequiredArgsConstructor
public class IdiomController {

    private final IdiomService idiomService;

    @GetMapping("/today")
    public ResponseEntity<IdiomDto> today() {
        return ResponseEntity.ok(idiomService.getToday());
    }

    @GetMapping
    public ResponseEntity<PageResponse<IdiomDto>> browse(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String difficulty,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(idiomService.browse(category, difficulty, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<IdiomDto> detail(@PathVariable Long id) {
        return ResponseEntity.ok(idiomService.getDetail(id));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> categories() {
        return ResponseEntity.ok(idiomService.getCategories());
    }

    @PostMapping("/{id}/bookmark")
    public ResponseEntity<Void> bookmark(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        idiomService.bookmark(userId, id);
        return ResponseEntity.status(201).build();
    }
}
