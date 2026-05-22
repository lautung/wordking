package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "weekly_reports")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class WeeklyReport {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "week_start", nullable = false)
    private LocalDate weekStart;

    @Column(name = "week_end", nullable = false)
    private LocalDate weekEnd;

    @Column(name = "study_days")
    @Builder.Default
    private Integer studyDays = 0;

    @Column(name = "words_learned")
    @Builder.Default
    private Integer wordsLearned = 0;

    @Column(name = "words_mastered")
    @Builder.Default
    private Integer wordsMastered = 0;

    @Column(name = "weakest_skill", length = 50)
    private String weakestSkill;

    @Column(name = "best_skill", length = 50)
    private String bestSkill;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "hardest_words")
    private String hardestWords;

    @Column(name = "suggested_goal")
    private String suggestedGoal;

    @Column(name = "created_at")
    private Instant createdAt;
}
