package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "study_settings")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StudySettings {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "daily_word_goal")
    @Builder.Default
    private Integer dailyWordGoal = 10;

    @Column(name = "reminder_enabled")
    @Builder.Default
    private Boolean reminderEnabled = true;

    @Column(name = "reminder_time")
    private LocalTime reminderTime;

    @Column(name = "streak_protection")
    @Builder.Default
    private Boolean streakProtection = false;

    @Column(name = "smart_reminder")
    @Builder.Default
    private Boolean smartReminder = true;

    @Column(name = "current_streak")
    @Builder.Default
    private Integer currentStreak = 0;

    @Column(name = "longest_streak")
    @Builder.Default
    private Integer longestStreak = 0;

    @Column(name = "last_streak_date")
    private LocalDate lastStreakDate;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
