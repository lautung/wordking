package com.wordking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "wordbook_items")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class WordbookItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "wordbook_id", nullable = false)
    private Long wordbookId;

    @Column(name = "item_type", nullable = false, length = 30)
    private String itemType;

    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @Column(name = "added_at")
    private Instant addedAt;
}
