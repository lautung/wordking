package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "learning_plans")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class LearningPlan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "plan_name", nullable = false, length = 100)
    private String planName;

    @Column(name = "hsk_level", nullable = false, length = 20)
    private String hskLevel;

    @Column(name = "total_words")
    @Builder.Default
    private Integer totalWords = 0;

    @Column(name = "words_completed")
    @Builder.Default
    private Integer wordsCompleted = 0;

    @Column(name = "daily_goal")
    @Builder.Default
    private Integer dailyGoal = 10;

    @Column(name = "started_at")
    private Instant startedAt;

    private Instant deadline;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
