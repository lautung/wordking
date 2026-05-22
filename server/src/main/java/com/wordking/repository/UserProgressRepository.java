package com.wordking.repository;

import com.wordking.model.UserProgress;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UserProgressRepository extends JpaRepository<UserProgress, Long> {
    Optional<UserProgress> findByUserIdAndWordId(Long userId, Long wordId);
    Page<UserProgress> findByUserId(Long userId, Pageable pageable);
    Page<UserProgress> findByUserIdAndFamiliarityLessThanEqual(Long userId, int familiarity, Pageable pageable);
    Page<UserProgress> findByUserIdAndIsFavoriteTrue(Long userId, Pageable pageable);
    Page<UserProgress> findByUserIdAndIsWeakTrue(Long userId, Pageable pageable);
    List<UserProgress> findByUserIdAndNextReviewBefore(Long userId, Instant now, Pageable pageable);
    long countByUserId(Long userId);
    long countByUserIdAndFamiliarityGreaterThanEqual(Long userId, int minFamiliarity);
    long countByUserIdAndFamiliarityGreaterThanEqualAndFamiliarityLessThan(Long userId, int min, int max);
    @Query("SELECT COUNT(up) FROM UserProgress up WHERE up.user.id = :userId AND up.nextReview <= :now")
    long countDueForReview(Long userId, Instant now);
    @Query("SELECT up FROM UserProgress up WHERE up.user.id = :userId ORDER BY up.correctCount * 1.0 / GREATEST(up.reviewCount, 1) ASC")
    List<UserProgress> findMistakes(Long userId, Pageable pageable);
}
