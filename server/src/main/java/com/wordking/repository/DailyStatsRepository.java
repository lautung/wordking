package com.wordking.repository;

import com.wordking.model.DailyStats;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyStatsRepository extends JpaRepository<DailyStats, Long> {
    Optional<DailyStats> findByUserIdAndStatDate(Long userId, LocalDate statDate);
    List<DailyStats> findByUserIdAndStatDateBetweenOrderByStatDateDesc(Long userId, LocalDate start, LocalDate end);
}
