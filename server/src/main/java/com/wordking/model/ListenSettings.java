package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "listen_settings")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ListenSettings {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "repeat_count")
    @Builder.Default
    private Integer repeatCount = 1;

    @Column(name = "playback_speed", precision = 3, scale = 1)
    @Builder.Default
    private BigDecimal playbackSpeed = BigDecimal.ONE;

    @Column(name = "auto_next")
    @Builder.Default
    private Boolean autoNext = true;

    @Column(name = "show_screen")
    @Builder.Default
    private Boolean showScreen = true;

    @Column(name = "background_play")
    @Builder.Default
    private Boolean backgroundPlay = false;

    @Column(name = "playback_order", length = 20)
    @Builder.Default
    private String playbackOrder = "sequential";

    @Column(name = "updated_at")
    private Instant updatedAt;
}
