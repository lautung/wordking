package com.wordking.repository;

import com.wordking.model.PlacementTest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlacementTestRepository extends JpaRepository<PlacementTest, Long> {
    List<PlacementTest> findByUserIdOrderByCompletedAtDesc(Long userId);
}
