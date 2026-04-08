package com.dailyprophet.application.feed;

import com.dailyprophet.domain.model.Article;
import com.dailyprophet.domain.model.FeedSource;
import com.dailyprophet.domain.repository.ArticleRepository;
import com.dailyprophet.domain.repository.FeedSourceRepository;
import com.dailyprophet.infrastructure.rss.FeedFetchException;
import com.dailyprophet.infrastructure.rss.NormalizedFeedEntry;
import com.dailyprophet.infrastructure.rss.RomeFeedClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Gestisce l'ingestione dei feed RSS: fetch → parsing → deduplication → persist.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeedIngestionService {

    private final FeedSourceRepository feedSourceRepository;
    private final ArticleRepository articleRepository;
    private final RomeFeedClient romeFeedClient;

    /**
     * Ingesta tutti i feed attivi. Ogni feed viene processato in modo indipendente:
     * un errore su un feed non blocca gli altri.
     *
     * @return numero totale di nuovi articoli salvati
     */
    @Transactional
    public int ingestAllActiveFeeds() {
        List<FeedSource> sources = feedSourceRepository.findByActiveTrue();
        log.info("Starting feed ingestion for {} active sources", sources.size());

        AtomicInteger totalSaved = new AtomicInteger(0);
        for (FeedSource source : sources) {
            try {
                int saved = ingestFeed(source);
                totalSaved.addAndGet(saved);
            } catch (FeedFetchException e) {
                log.warn("Failed to ingest feed '{}' ({}): {}", source.getName(), source.getUrl(), e.getMessage());
            } catch (Exception e) {
                log.error("Unexpected error processing feed '{}': {}", source.getName(), e.getMessage(), e);
            }
        }

        log.info("Feed ingestion complete. Total new articles saved: {}", totalSaved.get());
        return totalSaved.get();
    }

    /**
     * Ingesta una singola fonte RSS.
     *
     * @param source la fonte da processare
     * @return numero di nuovi articoli salvati
     */
    @Transactional
    public int ingestFeed(FeedSource source) {
        log.debug("Ingesting feed: {} ({})", source.getName(), source.getUrl());
        List<NormalizedFeedEntry> entries = romeFeedClient.parseEntries(source.getUrl());

        int savedCount = 0;
        for (NormalizedFeedEntry entry : entries) {
            if (entry.articleUrl() == null || entry.articleUrl().isBlank()) {
                log.debug("Skipping entry with no URL in feed '{}'", source.getName());
                continue;
            }

            String hash = computeHash(entry, source.getId());
            if (articleRepository.existsByHashSignature(hash)) {
                continue;
            }

            Article article = Article.builder()
                    .source(source)
                    .guid(entry.guid())
                    .articleUrl(entry.articleUrl())
                    .title(entry.title())
                    .summary(entry.summary())
                    .language(entry.language())
                    .publishedAt(entry.publishedAt())
                    .hashSignature(hash)
                    .build();

            articleRepository.save(article);
            savedCount++;
        }

        log.debug("Feed '{}': {} entries found, {} new articles saved", source.getName(), entries.size(), savedCount);
        return savedCount;
    }

    /**
     * Testa una fonte RSS senza salvare nulla, restituisce il numero di entry parsate.
     *
     * @param feedUrl URL del feed da testare
     * @return numero di entry trovate nel feed
     */
    public int testFeed(String feedUrl) {
        List<NormalizedFeedEntry> entries = romeFeedClient.parseEntries(feedUrl);
        return entries.size();
    }

    private String computeHash(NormalizedFeedEntry entry, Long sourceId) {
        String raw = sourceId + "|" + entry.articleUrl() + "|" + entry.title();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 è sempre disponibile in JDK standard
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
