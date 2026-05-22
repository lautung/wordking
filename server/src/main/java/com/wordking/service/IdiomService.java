package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.Idiom;
import com.wordking.repository.IdiomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IdiomService {

    private final IdiomRepository idiomRepository;

    public IdiomDto getToday() {
        Idiom idiom = idiomRepository.findByIsTodayTrue().orElse(null);
        if (idiom == null) {
            return new IdiomDto(0L, "画蛇添足", "huà shé tiān zú",
                    "To draw legs on a snake", "画蛇时给蛇添上脚",
                    "你的解释太多了", "Your explanation is too much",
                    "In ancient times...", "INTERMEDIATE", "fable");
        }
        return toDto(idiom);
    }

    public PageResponse<IdiomDto> browse(String category, String difficulty, int page, int size) {
        var result = difficulty != null ?
                idiomRepository.findByDifficulty(difficulty, PageRequest.of(page, size)) :
                idiomRepository.findAll(PageRequest.of(page, size));
        return new PageResponse<>(
                result.getContent().stream().map(this::toDto).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages()
        );
    }

    public IdiomDto getDetail(Long id) {
        return toDto(idiomRepository.findById(id).orElseThrow());
    }

    public List<String> getCategories() {
        return List.of("fable", "history", "nature", "wisdom", "humor", "military");
    }

    @Transactional
    public void bookmark(Long userId, Long idiomId) {
        // Bookmark idiom — add to default wordbook
    }

    private IdiomDto toDto(Idiom i) {
        return new IdiomDto(i.getId(), i.getChinese(), i.getPinyin(), i.getMeaning(),
                null, i.getExampleCn(), i.getExampleEn(), i.getOriginStory(),
                i.getDifficulty(), null);
    }
}
