package com.dailyprophet.infrastructure.tools.local;

import com.dailyprophet.domain.model.*;
import com.dailyprophet.domain.repository.*;
import com.dailyprophet.infrastructure.tools.AgentTool;
import com.dailyprophet.infrastructure.tools.ToolResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Tool: save_digest
 * Persiste il digest (o lo aggiorna se già esiste per oggi) e collega gli articoli.
 * Input atteso: { "userId": 1, "runId": 42, "content_markdown": "...", "article_ids": [1,2,3] }
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SaveDigestTool implements AgentTool {

    private final DailyDigestRepository digestRepository;
    private final ArticleRepository articleRepository;
    private final AgentRunRepository agentRunRepository;
    private final UserProfileRepository userProfileRepository;

    @Override
    public String name() {
        return "save_digest";
    }

    @Override
    @Transactional
    public ToolResult execute(Map<String, Object> input) {
        long userId = toLong(input.getOrDefault("userId", 1L));
        long runId = toLong(input.getOrDefault("runId", 0L));
        String markdown = (String) input.get("content_markdown");
        List<Long> articleIds = toIdList(input.get("article_ids"));

        if (markdown == null || markdown.isBlank()) {
            return ToolResult.fail("content_markdown mancante o vuoto");
        }

        UserProfile user = userProfileRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("UserProfile not found: " + userId));
        AgentRun run = agentRunRepository.findById(runId).orElse(null);

        LocalDate today = LocalDate.now();
        Optional<DailyDigest> existing = digestRepository.findByUserIdAndDigestDate(userId, today);

        DailyDigest digest;
        if (existing.isPresent()) {
            digest = existing.get();
            digest.setContentMarkdown(markdown);
            digest.setStatus("PUBLISHED");
            digest.setRun(run);
            digest.getDigestArticles().clear();
        } else {
            digest = DailyDigest.builder()
                    .user(user)
                    .run(run)
                    .digestDate(today)
                    .title("Digest del " + today)
                    .contentMarkdown(markdown)
                    .status("PUBLISHED")
                    .build();
        }

        List<Article> articles = articleRepository.findAllById(articleIds);
        for (int i = 0; i < articles.size(); i++) {
            digest.getDigestArticles().add(
                DigestArticle.builder()
                    .digest(digest)
                    .article(articles.get(i))
                    .rankPosition(i + 1)
                    .build()
            );
        }

        DailyDigest saved = digestRepository.save(digest);
        log.info("[save_digest] Digest id={} saved for userId={} with {} articles", saved.getId(), userId, articles.size());
        return ToolResult.ok(Map.of("digest_id", saved.getId(), "articles_linked", articles.size()));
    }

    private List<Long> toIdList(Object val) {
        if (val == null) return List.of();
        if (val instanceof List<?> list) {
            return list.stream()
                    .map(o -> (o instanceof Number n) ? n.longValue() : Long.parseLong(o.toString()))
                    .toList();
        }
        return List.of();
    }

    private long toLong(Object val) {
        if (val instanceof Number n) return n.longValue();
        return Long.parseLong(val.toString());
    }
}
