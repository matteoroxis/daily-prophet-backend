package com.dailyprophet.application.planning;

import com.dailyprophet.domain.model.UserProfile;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Costruisce i prompt per il PlannerService.
 */
@Component
public class PlanningPromptFactory {

    private static final String SYSTEM = """
            Sei un agente di pianificazione per un sistema di briefing notizie.
            Devi generare un piano di esecuzione JSON strutturato per soddisfare il goal dell'utente.
            Rispondi SOLO con il JSON del piano, senza testo aggiuntivo.
            I tool disponibili sono: fetch_feeds, rank_articles, compose_digest, save_digest.
            """;

    public String buildSystemPrompt() {
        return SYSTEM;
    }

    public String buildUserPrompt(UserProfile user, int maxIterations, int maxToolCalls) {
        String interests = user.getInterests().stream()
                .map(i -> i.getTopicName() + " (peso=" + i.getWeight() + ")")
                .collect(Collectors.joining(", "));

        return """
                Goal: Prepara il miglior digest mattutino per l'utente.
                
                Profilo utente:
                - ID: %d
                - Lingua preferita: %s
                - Stile di riepilogo: %s
                - Interessi: %s
                
                Genera un piano JSON con questa struttura esatta:
                {
                  "objective": "...",
                  "assumptions": ["...", "..."],
                  "steps": [
                    {
                      "id": "S1",
                      "action": "FETCH_FEEDS",
                      "toolName": "fetch_feeds",
                      "successCriteria": "Almeno 1 articolo ingestato",
                      "inputHints": {}
                    },
                    {
                      "id": "S2",
                      "action": "RANK_ARTICLES",
                      "toolName": "rank_articles",
                      "successCriteria": "Almeno 5 articoli rilevanti trovati",
                      "inputHints": {"userId": %d, "topN": 20}
                    },
                    {
                      "id": "S3",
                      "action": "COMPOSE_DIGEST",
                      "toolName": "compose_digest",
                      "successCriteria": "Digest markdown non vuoto",
                      "inputHints": {"userId": %d}
                    },
                    {
                      "id": "S4",
                      "action": "SAVE_DIGEST",
                      "toolName": "save_digest",
                      "successCriteria": "Digest salvato nel database",
                      "inputHints": {"userId": %d}
                    }
                  ],
                  "stopConditions": {
                    "maxIterations": %d,
                    "maxToolCalls": %d,
                    "maxElapsedSeconds": 300
                  }
                }
                """.formatted(
                user.getId(), user.getDigestLanguage(), user.getSummaryStyle(),
                interests.isEmpty() ? "nessuno specificato" : interests,
                user.getId(), user.getId(), user.getId(),
                maxIterations, maxToolCalls
        );
    }
}
