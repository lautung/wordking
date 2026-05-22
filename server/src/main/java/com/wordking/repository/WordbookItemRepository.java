package com.wordking.repository;

import com.wordking.model.WordbookItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WordbookItemRepository extends JpaRepository<WordbookItem, Long> {
    List<WordbookItem> findByWordbookId(Long wordbookId);
    Optional<WordbookItem> findByWordbookIdAndItemTypeAndItemId(Long wordbookId, String itemType, Long itemId);
    boolean existsByItemTypeAndItemId(String itemType, Long itemId);
    long countByWordbookId(Long wordbookId);
}
