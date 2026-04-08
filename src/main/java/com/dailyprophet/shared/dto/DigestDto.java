package com.dailyprophet.shared.dto;

import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class DigestDto {

    private DigestDto() {}

    @Builder
    public record Summary(
            Long id,
            Long userId,
            LocalDate digestDate,
            String title,
            String status,
            LocalDateTime createdAt,
            int articleCount
    ) {}

    @Builder
    public record Detail(
            Long id,
            Long userId,
            LocalDate digestDate,
            String title,
            String contentMarkdown,
            String contentHtml,
            String status,
            LocalDateTime createdAt,
            List<DigestArticleItem> articles
    ) {}

    @Builder
    public record DigestArticleItem(
            Long articleId,
            int rankPosition,
            String title,
            String articleUrl,
            String sourceName,
            String summary,
            String rationale
    ) {}
}
