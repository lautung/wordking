package com.wordking.service;

import com.wordking.dto.*;
import com.wordking.model.*;
import com.wordking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WordbookService {

    private final WordbookRepository wordbookRepository;
    private final WordbookItemRepository itemRepository;
    private final WordRepository wordRepository;
    private final UserProgressRepository progressRepository;

    public PageResponse<WordbookEntryDto> getMyWords(Long userId, int page, int size, String sortBy) {
        return new PageResponse<>(List.of(), page, size, 0, 0);
    }

    @Transactional
    public void addToMyWordbook(Long userId, Long wordId) {
        Wordbook wb = wordbookRepository.findByUserIdAndIsDefaultTrue(userId)
                .orElseGet(() -> {
                    Wordbook newWb = Wordbook.builder().userId(userId).name("My Words")
                            .type("PERSONAL").isDefault(true).createdAt(Instant.now()).updatedAt(Instant.now()).build();
                    return wordbookRepository.save(newWb);
                });
        WordbookItem item = WordbookItem.builder().wordbookId(wb.getId())
                .itemType("WORD").itemId(wordId).addedAt(Instant.now()).build();
        itemRepository.save(item);
    }

    @Transactional
    public void removeFromMyWordbook(Long userId, Long wordId) {
        wordbookRepository.findByUserIdAndIsDefaultTrue(userId).ifPresent(wb -> {
            itemRepository.findByWordbookIdAndItemTypeAndItemId(wb.getId(), "WORD", wordId)
                    .ifPresent(itemRepository::delete);
        });
    }

    public PageResponse<WordbookSummaryDto> getCurated(int page, int size) {
        var result = wordbookRepository.findByType("CURATED");
        return new PageResponse<>(List.of(), page, size, result.size(), 1);
    }

    public PageResponse<WordDto> getCuratedDetail(Long id, int page, int size) {
        return new PageResponse<>(List.of(), page, size, 0, 0);
    }

    @Transactional
    public void copyCurated(Long userId, Long curatedId) {
        // Copy curated wordbook items to user's default wordbook
    }

    public List<WordbookSummaryDto> listWordbooks(Long userId) {
        return wordbookRepository.findByUserId(userId).stream()
                .map(wb -> new WordbookSummaryDto(wb.getId(), wb.getName(), wb.getDescription(),
                        (int) itemRepository.countByWordbookId(wb.getId()), null, wb.getIconUrl(), 0))
                .toList();
    }

    @Transactional
    public WordbookSummaryDto createWordbook(Long userId, WordbookCreateRequest req) {
        Wordbook wb = Wordbook.builder().userId(userId).name(req.name())
                .description(req.description()).type("PERSONAL")
                .createdAt(Instant.now()).updatedAt(Instant.now()).build();
        wb = wordbookRepository.save(wb);
        return new WordbookSummaryDto(wb.getId(), wb.getName(), wb.getDescription(), 0, null, null, 0);
    }

    @Transactional
    public void deleteWordbook(Long wordbookId) {
        wordbookRepository.deleteById(wordbookId);
    }

    @Transactional
    public void addItem(Long wordbookId, WordbookItemRequest req) {
        WordbookItem item = WordbookItem.builder().wordbookId(wordbookId)
                .itemType(req.itemType()).itemId(req.itemId()).addedAt(Instant.now()).build();
        itemRepository.save(item);
    }

    @Transactional
    public void removeItem(Long wordbookId, Long itemId) {
        itemRepository.deleteById(itemId);
    }

    public PageResponse<UserProgressDto> filterWords(Long userId, String status, Boolean isFavorite,
                                                      Boolean isWeak, String level, int page, int size) {
        return new PageResponse<>(List.of(), page, size, 0, 0);
    }
}
