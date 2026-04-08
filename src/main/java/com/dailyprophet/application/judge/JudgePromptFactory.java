package com.dailyprophet.application.judge;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Costruisce i prompt per il JudgeService.
 */
@Component
public class JudgePromptFactory {

    private static final String SYSTEM = """
            Sei un giudice di qualità per un sistema di briefing notizie.
            Valuta se il digest corrente soddisfa i criteri di qualità.
            Rispondi SOLO con il JSON del verdetto, senza testo aggiuntivo.
            Valori possibili per verdict: FINISH, CONTINUE, RETRY, FAIL
            """;

    public String buildSystemPrompt() {
        return SYSTEM;
    }

    public String buildUserPrompt(int iteration, int articlesFound, boolean digestComposed,
                                   boolean digestSaved, List<String> topics, Map<String, Object> stepResults) {
        return """
                Iterazione corrente: %d
                Articoli trovati e classificati: %d
                Digest composto: %s
                Digest salvato: %s
                Topic attesi dall'utente: %s
                
                Risultati degli step precedenti: %s
                
                Genera un verdetto JSON con questa struttura esatta:
                {
                  "verdict": "FINISH",
                  "score": 0.85,
                  "coverage": {
                    "notizie_generali": true,
                    "tecnologia": true
                  },
                  "issues": [],
                  "recommendedActions": []
                }
                
                Regole:
                - Se il digest è salvato e ci sono almeno 3 articoli → verdict = FINISH
                - Se il digest non è stato composto ma ci sono articoli → verdict = RETRY
                - Se non ci sono articoli dopo il fetch → verdict = CONTINUE (ri-fetch)
                - Se l'iterazione supera 4 → verdict = FAIL
                """.formatted(
                iteration, articlesFound, digestComposed, digestSaved,
                topics.isEmpty() ? "nessuno specificato" : String.join(", ", topics),
                stepResults.toString()
        );
    }
}
