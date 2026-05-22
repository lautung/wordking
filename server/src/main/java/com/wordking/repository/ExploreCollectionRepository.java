package com.wordking.repository;

import com.wordking.model.ExploreCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExploreCollectionRepository extends JpaRepository<ExploreCollection, Long> {
    List<ExploreCollection> findByTypeAndIsActiveTrueOrderBySortOrder(String type);
    List<ExploreCollection> findByIsActiveTrueOrderBySortOrder();
}
