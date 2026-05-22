package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.ExploreCollection;
import com.wordking.model.ExploreItem;
import com.wordking.repository.ExploreCollectionRepository;
import com.wordking.repository.ExploreItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExploreService {

    private final ExploreCollectionRepository collectionRepository;
    private final ExploreItemRepository itemRepository;

    public ExploreTodayDto getToday() {
        return new ExploreTodayDto(1L, LocalDate.now().toString(),
                "Ordering at a Chinese restaurant",
                "When you want to order food in China, you can say: 我要一个...",
                "当你想在中国点餐时，你可以说：我要一个...",
                List.of(), "/images/restaurant.jpg");
    }

    public List<WordbookSummaryDto> getWordbooks() {
        return collectionRepository.findByTypeAndIsActiveTrueOrderBySortOrder("WORDBOOK").stream()
                .map(c -> new WordbookSummaryDto(c.getId(), c.getTitle(), c.getDescription(), 0, c.getDifficulty(), c.getIconUrl(), 0))
                .toList();
    }

    public PageResponse<Object> getReadings(String type, int page, int size) {
        return new PageResponse<>(List.of(), page, size, 0, 0);
    }

    public PageResponse<Object> getDialogues(int page, int size) {
        return new PageResponse<>(List.of(), page, size, 0, 0);
    }
}
