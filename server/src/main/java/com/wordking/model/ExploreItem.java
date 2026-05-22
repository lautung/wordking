package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "explore_items")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ExploreItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "collection_id", nullable = false)
    private Long collectionId;

    @Column(name = "word_id")
    private Long wordId;

    @Column(nullable = false)
    private String title;

    @Column
    private String content;

    @Column(name = "content_cn")
    private String contentCn;

    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(name = "estimated_time_minutes")
    private Integer estimatedTimeMinutes;

    @Column(name = "word_count")
    private Integer wordCount;

    @Column(name = "related_wordbook_id")
    private Long relatedWordbookId;

    @Column(name = "created_at")
    private Instant createdAt;
}
