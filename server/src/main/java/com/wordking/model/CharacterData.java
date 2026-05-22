package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;

@Entity
@Table(name = "character_data")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CharacterData {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String character;

    @Column(nullable = false)
    private String pinyin;

    @Column(nullable = false)
    private String meaning;

    @Column(name = "stroke_count")
    private Integer strokeCount;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "stroke_order")
    private String strokeOrder;

    @Column(columnDefinition = "text[]")
    private String[] components;

    @Column(length = 50)
    private String radical;

    @Column
    private String mnemonic;

    @Column(name = "audio_url")
    private String audioUrl;

    @Column(name = "created_at")
    private Instant createdAt;
}
