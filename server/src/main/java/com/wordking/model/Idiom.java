package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "idioms")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Idiom {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String chinese;

    @Column(nullable = false)
    private String pinyin;

    @Column(nullable = false)
    private String meaning;

    @Column(name = "example_cn")
    private String exampleCn;

    @Column(name = "example_en")
    private String exampleEn;

    @Column(name = "origin_story")
    private String originStory;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String difficulty = "MEDIUM";

    @Column(name = "audio_url")
    private String audioUrl;

    @Column(name = "is_today")
    @Builder.Default
    private Boolean isToday = false;

    @Column(name = "created_at")
    private Instant createdAt;
}
