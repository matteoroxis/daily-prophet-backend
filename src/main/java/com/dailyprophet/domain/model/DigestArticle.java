package com.dailyprophet.domain.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "digest_article", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"digest_id", "article_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DigestArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "digest_id", nullable = false)
    private DailyDigest digest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Column(name = "rank_position", nullable = false)
    private Integer rankPosition;

    @Column(columnDefinition = "TEXT")
    private String rationale;
}
