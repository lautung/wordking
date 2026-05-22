package com.wordking.service;

import com.wordking.dto.PageResponse;
import com.wordking.dto.WordDto;
import com.wordking.model.Word;
import com.wordking.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WordService {

    private final WordRepository wordRepository;

    public PageResponse<WordDto> listWords(String level, String category, int page, int size, String sort) {
        Page<Word> result;
        PageRequest pageable = PageRequest.of(page, size);
        if (level != null) {
            result = wordRepository.findByLevel(level, pageable);
        } else if (category != null) {
            result = wordRepository.findByCategory(category, pageable);
        } else {
            result = wordRepository.findAll(pageable);
        }
        return new PageResponse<>(
                result.getContent().stream().map(this::toDto).toList(),
                result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages()
        );
    }

    public WordDto getWord(Long id) {
        return wordRepository.findById(id).map(this::toDto).orElseThrow();
    }

    public PageResponse<WordDto> getWordsByLevel(String level, int page, int size) {
        Page<Word> result = wordRepository.findByLevel(level, PageRequest.of(page, size));
        return new PageResponse<>(
                result.getContent().stream().map(this::toDto).toList(),
                result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages()
        );
    }

    public List<String> getCategories() {
        return wordRepository.findDistinctCategories();
    }

    @Transactional
    public WordDto createWord(WordDto dto) {
        Word word = Word.builder()
                .chinese(dto.chinese()).traditional(dto.traditional()).pinyin(dto.pinyin())
                .english(dto.english()).level(dto.level()).category(dto.category())
                .audioUrl(dto.audioUrl()).exampleCn(dto.exampleCn()).exampleEn(dto.exampleEn())
                .tags(dto.tags()).characters(dto.characters()).difficulty(dto.difficulty())
                .build();
        return toDto(wordRepository.save(word));
    }

    private WordDto toDto(Word w) {
        return new WordDto(w.getId(), w.getChinese(), w.getTraditional(), w.getPinyin(),
                w.getEnglish(), w.getLevel(), w.getCategory(), w.getAudioUrl(),
                w.getExampleCn(), w.getExampleEn(), w.getTags(), w.getCharacters(),
                w.getDifficulty(), w.getCreatedAt());
    }
}
