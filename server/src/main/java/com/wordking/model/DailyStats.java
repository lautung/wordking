package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "daily_stats")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DailyStats {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "stat_date", nullable = false)
    private LocalDate statDate;

    @Column(name = "words_learned")
    @Builder.Default
    private Integer wordsLearned = 0;

    @Column(name = "words_reviewed")
    @Builder.Default
    private Integer wordsReviewed = 0;

    @Column(name = "correct_count")
    @Builder.Default
    private Integer correctCount = 0;

    @Column(name = "incorrect_count")
    @Builder.Default
    private Integer incorrectCount = 0;

    @Column(name = "minutes_studied")
    @Builder.Default
    private Integer minutesStudied = 0;

    @Column(name = "chat_sessions")
    @Builder.Default
    private Integer chatSessions = 0;

    @Column(name = "dictation_accuracy", precision = 5, scale = 2)
    private BigDecimal dictationAccuracy;

    @Column(name = "tone_accuracy", precision = 5, scale = 2)
    private BigDecimal toneAccuracy;

    @Column(name = "writing_accuracy", precision = 5, scale = 2)
    private BigDecimal writingAccuracy;

    @Column(name = "listening_minutes")
    @Builder.Default
    private Integer listeningMinutes = 0;
}
