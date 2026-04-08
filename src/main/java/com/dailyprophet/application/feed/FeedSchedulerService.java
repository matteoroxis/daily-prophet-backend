package com.dailyprophet.application.feed;

import com.dailyprophet.application.runtime.GoalSubmissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Trigger schedulato per l'ingestione periodica dei feed e per il goal mattutino.
 * Delega la logica a {@link FeedIngestionService} e {@link GoalSubmissionService},
 * mantenendo la separazione tra trigger operativo e logica di business.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeedSchedulerService {

    private final FeedIngestionService feedIngestionService;
    private final GoalSubmissionService goalSubmissionService;

    /**
     * Ingestione mattutina alle 06:00 — pre-popola gli articoli prima che l'agente parta.
     */
    @Scheduled(cron = "${dailyprophet.scheduler.morning-ingest-cron:0 0 6 * * *}")
    public void runMorningIngestion() {
        log.info("Scheduled morning feed ingestion started");
        int saved = feedIngestionService.ingestAllActiveFeeds();
        log.info("Scheduled morning feed ingestion completed. New articles: {}", saved);
    }

    /**
     * Goal digest mattutino alle 07:00 — avvia il runtime agentico per generare il briefing.
     */
    @Scheduled(cron = "${dailyprophet.scheduler.morning-digest-cron:0 0 7 * * *}")
    public void runMorningDigest() {
        log.info("Scheduled morning digest goal trigger");
        goalSubmissionService.submitScheduledMorningDigest();
    }

    /**
     * Aggiornamento periodico ogni ora (07:00-23:00) per feed intraday.
     */
    @Scheduled(cron = "${dailyprophet.scheduler.hourly-ingest-cron:0 0 7-23 * * *}")
    public void runHourlyIngestion() {
        log.debug("Hourly feed ingestion started");
        feedIngestionService.ingestAllActiveFeeds();
    }
}
