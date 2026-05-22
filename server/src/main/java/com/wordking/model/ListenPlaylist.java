package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "listen_playlists")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ListenPlaylist {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 30)
    private String type;

    @Column(name = "wordbook_id")
    private Long wordbookId;

    @Column(name = "created_at")
    private Instant createdAt;
}
