package com.wordking.repository;

import com.wordking.model.LearningPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LearningPlanRepository extends JpaRepository<LearningPlan, Long> {
    Optional<LearningPlan> findByUserIdAndIsActiveTrue(Long userId);
}
