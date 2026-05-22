package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "scenarios")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Scenario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, length = 20)
    private String difficulty;

    @Column(name = "icon_url")
    private String iconUrl;

    @Column(name = "system_prompt")
    private String systemPrompt;

    @Column(name = "created_at")
    private Instant createdAt;
}
