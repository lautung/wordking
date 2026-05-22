package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "users")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Column(name = "native_language", length = 10)
    @Builder.Default
    private String nativeLanguage = "en";

    @Column(length = 20)
    @Builder.Default
    private String level = "BEGINNER";

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(length = 20)
    @Builder.Default
    private String role = "USER";

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
