package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "words")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Word {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String chinese;

    @Column(nullable = false)
    private String pinyin;

    @Column(nullable = false)
    private String english;

    @Column(nullable = false, length = 20)
    private String level;

    @Column(length = 50)
    private String category;

    @Column(name = "audio_url")
    private String audioUrl;

    @Column(name = "example_cn")
    private String exampleCn;

    @Column(name = "example_en")
    private String exampleEn;

    @Column(length = 100)
    private String traditional;

    @Column(columnDefinition = "text[]")
    private String[] tags;

    @Column(columnDefinition = "text[]")
    private String[] characters;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String difficulty = "MEDIUM";

    @Column(name = "created_at")
    private Instant createdAt;
}
