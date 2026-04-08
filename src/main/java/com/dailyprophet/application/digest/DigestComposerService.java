package com.dailyprophet.application.digest;

import com.dailyprophet.domain.model.Article;
import com.dailyprophet.domain.model.UserProfile;
import com.dailyprophet.domain.repository.ArticleRepository;
import com.dailyprophet.domain.repository.UserProfileRepository;
import com.dailyprophet.infrastructure.ai.SpringAiChatGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Chiama il LLM per generare il testo markdown del digest a partire dagli articoli selezionati.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DigestComposerService {

    private final ArticleRepository articleRepository;
    private final UserProfileRepository userProfileRepository;
    private final SpringAiChatGateway chatGateway;

    private static final String SYSTEM = """
            Sei un giornalista esperto che scrive briefing mattutini concisi e informativi.
            Scrivi in markdown. Includi titoli di sezione, un breve sommario per ogni notizia
            e un link all'articolo originale. Sii preciso, obiettivo e professionale.
            """;

    public String compose(long userId, List<Long> articleIds) {
        UserProfile user = userProfileRepository.findById(userId).orElseThrow();
        List<Article> articles = articleRepository.findAllById(articleIds);

        if (articles.isEmpty()) {
            return "# Nessuna notizia rilevante oggi\n\nNon sono stati trovati articoli per i tuoi interessi.";
        }

        String articleSummaries = articles.stream()
                .limit(20)
                .map(a -> "- **%s** ([link](%s))\n  %s".formatted(
                        a.getTitle(),
                        a.getArticleUrl(),
                        a.getSummary() != null ? a.getSummary() : ""))
                .collect(Collectors.joining("\n"));

        String interests = user.getInterests().stream()
                .map(i -> i.getTopicName())
                .collect(Collectors.joining(", "));

        String userPrompt = """
                Genera un digest mattutino in lingua %s, stile %s.
                
                Interessi principali dell'utente: %s
                
                Articoli da includere:
                %s
                
                Scrivi il digest completo in markdown con:
                1. Un titolo principale con la data
                2. Sezioni per topic (se applicabile)
                3. Per ogni notizia: titolo in grassetto, breve riassunto (2-3 frasi), link
                4. Una conclusione breve
                """.formatted(
                user.getDigestLanguage(),
                user.getSummaryStyle(),
                interests.isEmpty() ? "notizie generali" : interests,
                articleSummaries
        );

        log.info("Composing digest for userId={} with {} articles", userId, articles.size());
        return chatGateway.callText(SYSTEM, userPrompt);
    }
}
