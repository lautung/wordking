package com.wordking.controller;

import com.wordking.dto.PageResponse;
import com.wordking.dto.WordDto;
import com.wordking.service.WordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/words")
@RequiredArgsConstructor
public class WordController {

    private final WordService wordService;

    @GetMapping
    public ResponseEntity<PageResponse<WordDto>> list(
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,asc") String sort) {
        return ResponseEntity.ok(wordService.listWords(level, category, page, size, sort));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WordDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(wordService.getWord(id));
    }

    @GetMapping("/level/{level}")
    public ResponseEntity<PageResponse<WordDto>> getByLevel(
            @PathVariable String level,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(wordService.getWordsByLevel(level, page, size));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> categories() {
        return ResponseEntity.ok(wordService.getCategories());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WordDto> create(@RequestBody WordDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(wordService.createWord(dto));
    }
}
