package com.dailyprophet.infrastructure.tools.local;

import com.dailyprophet.domain.model.Article;
import com.dailyprophet.domain.model.UserProfile;
import com.dailyprophet.domain.repository.ArticleRepository;
import com.dailyprophet.domain.repository.UserProfileRepository;
import com.dailyprophet.infrastructure.tools.AgentTool;
import com.dailyprophet.infrastructure.tools.ToolResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Tool: rank_articles
 * Recupera gli articoli recenti (ultime 24h), li ordina per rilevanza rispetto
 * agli interessi dell'utente e restituisce i top N id.
 * Input atteso: { "userId": 1, "topN": 20 }
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RankArticlesTool implements AgentTool {

    private final ArticleRepository articleRepository;
    private final UserProfileRepository userProfileRepository;

    private static final int DEFAULT_TOP_N = 20;

    @Override
    public String name() {
        return "rank_articles";
    }

    @Override
    public ToolResult execute(Map<String, Object> input) {
        long userId = toLong(input.getOrDefault("userId", 1L));
        int topN = toInt(input.getOrDefault("topN", DEFAULT_TOP_N));

        Optional<UserProfile> profileOpt = userProfileRepository.findById(userId);
        if (profileOpt.isEmpty()) {
            return ToolResult.fail("UserProfile non trovato per id=" + userId);
        }
        UserProfile profile = profileOpt.get();
        Set<String> interestTopics = profile.getInterests().stream()
                .map(i -> i.getTopicName().toLowerCase())
                .collect(Collectors.toSet());

        LocalDateTime since = LocalDateTime.now().minusHours(24);
        Page<Article> recent = articleRepository.findRecentArticles(since, PageRequest.of(0, 200));

        List<ScoredArticle> scored = recent.stream()
                .map(a -> new ScoredArticle(a.getId(), score(a, interestTopics)))
                .sorted(Comparator.comparingDouble(ScoredArticle::score).reversed())
                .limit(topN)
                .toList();

        List<Long> topIds = scored.stream().map(ScoredArticle::id).toList();
        log.info("[rank_articles] Ranked {} articles, returning top {}", recent.getNumberOfElements(), topIds.size());

        return ToolResult.ok(Map.of(
                "article_ids", topIds,
                "total_candidates", recent.getNumberOfElements()
        ));
    }

    private double score(Article a, Set<String> topics) {
        double score = 0.5; // base score
        if (a.getTitle() != null) {
            String title = a.getTitle().toLowerCase();
            for (String topic : topics) {
                if (title.contains(topic)) score += 0.3;
            }
        }
        if (a.getSummary() != null) {
            String summary = a.getSummary().toLowerCase();
            for (String topic : topics) {
                if (summary.contains(topic)) score += 0.1;
            }
        }
        if (a.getImportanceScore() != null) {
            score += a.getImportanceScore().doubleValue() * 0.2;
        }
        return Math.min(score, 1.0);
    }

    private record ScoredArticle(Long id, double score) {}

    private long toLong(Object val) {
        if (val instanceof Number n) return n.longValue();
        return Long.parseLong(val.toString());
    }

    private int toInt(Object val) {
        if (val instanceof Number n) return n.intValue();
        return Integer.parseInt(val.toString());
    }
}
