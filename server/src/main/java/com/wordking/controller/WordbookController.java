package com.wordking.controller;

import com.wordking.dto.*;
import com.wordking.service.WordbookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wordbook")
@RequiredArgsConstructor
public class WordbookController {

    private final WordbookService wordbookService;

    @GetMapping("/my")
    public ResponseEntity<PageResponse<WordbookEntryDto>> myWords(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "addedAt") String sortBy) {
        return ResponseEntity.ok(wordbookService.getMyWords(userId, page, size, sortBy));
    }

    @PostMapping("/my")
    public ResponseEntity<Void> addWord(@AuthenticationPrincipal Long userId, @RequestBody java.util.Map<String, Long> req) {
        wordbookService.addToMyWordbook(userId, req.get("wordId"));
        return ResponseEntity.status(201).build();
    }

    @DeleteMapping("/my/{wordId}")
    public ResponseEntity<Void> removeWord(@AuthenticationPrincipal Long userId, @PathVariable Long wordId) {
        wordbookService.removeFromMyWordbook(userId, wordId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/curated")
    public ResponseEntity<PageResponse<WordbookSummaryDto>> curated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(wordbookService.getCurated(page, size));
    }

    @GetMapping("/curated/{id}")
    public ResponseEntity<PageResponse<WordDto>> curatedDetail(@PathVariable Long id,
                                                                 @RequestParam(defaultValue = "0") int page,
                                                                 @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(wordbookService.getCuratedDetail(id, page, size));
    }

    @PostMapping("/curated/{id}/copy")
    public ResponseEntity<Void> copyCurated(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        wordbookService.copyCurated(userId, id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/list")
    public ResponseEntity<List<WordbookSummaryDto>> list(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(wordbookService.listWordbooks(userId));
    }

    @PostMapping("/create")
    public ResponseEntity<WordbookSummaryDto> create(@AuthenticationPrincipal Long userId,
                                                      @Valid @RequestBody WordbookCreateRequest req) {
        return ResponseEntity.status(201).body(wordbookService.createWordbook(userId, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        wordbookService.deleteWordbook(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<Void> addItem(@PathVariable Long id, @Valid @RequestBody WordbookItemRequest req) {
        wordbookService.addItem(id, req);
        return ResponseEntity.status(201).build();
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<Void> removeItem(@PathVariable Long id, @PathVariable Long itemId) {
        wordbookService.removeItem(id, itemId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my/filter")
    public ResponseEntity<PageResponse<UserProgressDto>> filter(
            @AuthenticationPrincipal Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean isFavorite,
            @RequestParam(required = false) Boolean isWeak,
            @RequestParam(required = false) String level,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(wordbookService.filterWords(userId, status, isFavorite, isWeak, level, page, size));
    }
}
