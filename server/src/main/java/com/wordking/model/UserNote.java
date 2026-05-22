package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "user_notes")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserNote {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "noteable_type", nullable = false, length = 30)
    private String noteableType;

    @Column(name = "noteable_id", nullable = false)
    private Long noteableId;

    @Column(nullable = false)
    private String content;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
