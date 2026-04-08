package com.dailyprophet.infrastructure.rss;

import lombok.Builder;

import java.time.LocalDateTime;

/**
 * Rappresentazione normalizzata di una entry RSS/Atom.
 * Isola il domain layer dalla dipendenza diretta verso ROME.
 */
@Builder
public record NormalizedFeedEntry(
        String guid,
        String articleUrl,
        String title,
        String summary,
        String language,
        LocalDateTime publishedAt
) {}
