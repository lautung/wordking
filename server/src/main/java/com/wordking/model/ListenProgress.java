package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "listen_progress")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ListenProgress {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "playlist_id", nullable = false)
    private Long playlistId;

    @Column(name = "current_index")
    @Builder.Default
    private Integer currentIndex = 0;

    @Column(name = "total_words")
    @Builder.Default
    private Integer totalWords = 0;

    @Column(name = "completion_rate", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal completionRate = BigDecimal.ZERO;

    @Column(name = "skip_count")
    @Builder.Default
    private Integer skipCount = 0;

    @Column(name = "replay_count")
    @Builder.Default
    private Integer replayCount = 0;

    @Column(name = "favorite_count")
    @Builder.Default
    private Integer favoriteCount = 0;

    @Column(name = "last_played_at")
    private Instant lastPlayedAt;
}
