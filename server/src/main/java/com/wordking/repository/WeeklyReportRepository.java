package com.wordking.repository;

import com.wordking.model.WeeklyReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface WeeklyReportRepository extends JpaRepository<WeeklyReport, Long> {
    Optional<WeeklyReport> findTopByUserIdOrderByWeekStartDesc(Long userId);
}
