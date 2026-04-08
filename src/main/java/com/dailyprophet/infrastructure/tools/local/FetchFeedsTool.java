package com.dailyprophet.infrastructure.tools.local;

import com.dailyprophet.application.feed.FeedIngestionService;
import com.dailyprophet.infrastructure.tools.AgentTool;
import com.dailyprophet.infrastructure.tools.ToolResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Tool: fetch_feeds
 * Ingesta tutti i feed RSS attivi e restituisce il numero di articoli salvati.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FetchFeedsTool implements AgentTool {

    private final FeedIngestionService feedIngestionService;

    @Override
    public String name() {
        return "fetch_feeds";
    }

    @Override
    public ToolResult execute(Map<String, Object> input) {
        log.info("[fetch_feeds] Starting feed ingestion");
        int saved = feedIngestionService.ingestAllActiveFeeds();
        log.info("[fetch_feeds] Ingested {} new articles", saved);
        return ToolResult.ok(Map.of("articles_ingested", saved));
    }
}
