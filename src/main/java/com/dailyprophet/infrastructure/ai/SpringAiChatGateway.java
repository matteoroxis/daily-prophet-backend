package com.dailyprophet.infrastructure.ai;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

/**
 * Gateway verso il LLM tramite Spring AI ChatClient.
 * Centralizza le chiamate ai modelli e gestisce retry/logging.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SpringAiChatGateway {

    private final ChatClient chatClient;

    /**
     * Invoca il modello e ottiene una risposta strutturata mappata su {@code responseType}.
     * Spring AI usa BeanOutputConverter internamente per trasformare il JSON del LLM nell'oggetto.
     */
    public <T> T callStructured(String systemPrompt, String userPrompt, Class<T> responseType) {
        log.debug("Calling LLM with structured output type={}", responseType.getSimpleName());
        return chatClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .entity(responseType);
    }

    /**
     * Invoca il modello e restituisce testo libero (es. per la composizione del digest).
     */
    public String callText(String systemPrompt, String userPrompt) {
        log.debug("Calling LLM for text generation");
        return chatClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .content();
    }
}
