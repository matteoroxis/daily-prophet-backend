package com.dailyprophet.infrastructure.tools.local;

import com.dailyprophet.application.digest.DigestComposerService;
import com.dailyprophet.infrastructure.tools.AgentTool;
import com.dailyprophet.infrastructure.tools.ToolResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Tool: compose_digest
 * Chiama il LLM per generare il testo markdown del digest a partire da una lista di article_ids.
 * Input atteso: { "userId": 1, "article_ids": [1, 2, 3, ...] }
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ComposeDigestTool implements AgentTool {

    private final DigestComposerService digestComposerService;

    @Override
    public String name() {
        return "compose_digest";
    }

    @Override
    public ToolResult execute(Map<String, Object> input) {
        long userId = toLong(input.getOrDefault("userId", 1L));
        List<Long> articleIds = toIdList(input.get("article_ids"));

        if (articleIds.isEmpty()) {
            return ToolResult.fail("Nessun articolo fornito per la composizione del digest");
        }

        log.info("[compose_digest] Composing digest for userId={} with {} articles", userId, articleIds.size());
        String markdown = digestComposerService.compose(userId, articleIds);
        return ToolResult.ok(Map.of("content_markdown", markdown));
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
