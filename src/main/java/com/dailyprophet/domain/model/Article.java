package com.dailyprophet.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "article", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"source_id", "article_url"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id", nullable = false)
    private FeedSource source;

    private String guid;

    @Column(name = "article_url", nullable = false)
    private String articleUrl;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(name = "content_raw", columnDefinition = "TEXT")
    private String contentRaw;

    private String language;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "fetched_at", nullable = false)
    @Builder.Default
    private LocalDateTime fetchedAt = LocalDateTime.now();

    @Column(name = "hash_signature")
    private String hashSignature;

    @Column(name = "canonical_event_key")
    private String canonicalEventKey;

    @Column(name = "importance_score", precision = 8, scale = 4)
    private BigDecimal importanceScore;
}
