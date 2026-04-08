package com.dailyprophet.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "feed_source")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedSource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String url;

    @Column(name = "site_type", nullable = false)
    @Builder.Default
    private String siteType = "RSS";

    private String language;

    @Column(name = "trust_score", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal trustScore = BigDecimal.valueOf(0.5);

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(name = "poll_frequency_minutes", nullable = false)
    @Builder.Default
    private Integer pollFrequencyMinutes = 60;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "source", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Article> articles = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
