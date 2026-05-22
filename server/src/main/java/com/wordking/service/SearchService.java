package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.Word;
import com.wordking.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchService {

    private final WordRepository wordRepository;

    public PageResponse<SearchResultDto> search(String query, String type, int page, int size) {
        var result = wordRepository.search(query, PageRequest.of(page, size));
        return new PageResponse<>(
                result.getContent().stream().map(w -> new SearchResultDto(
                        "WORD", w.getId(), w.getChinese(), w.getPinyin(), w.getEnglish(),
                        w.getLevel(), "english", false, 0
                )).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages()
        );
    }
}
