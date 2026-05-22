package com.wordking.repository;

import com.wordking.model.ExploreItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExploreItemRepository extends JpaRepository<ExploreItem, Long> {
    List<ExploreItem> findByCollectionIdOrderBySortOrder(Long collectionId);
}
