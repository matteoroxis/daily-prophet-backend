package com.dailyprophet.application.judge;

import com.dailyprophet.infrastructure.ai.SpringAiChatGateway;
import com.dailyprophet.shared.dto.JudgeVerdictDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Valuta la qualità del digest parziale e decide se continuare, riprovare o terminare.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JudgeService {

    private final SpringAiChatGateway chatGateway;
    private final JudgePromptFactory promptFactory;

    public JudgeVerdictDto evaluate(
            int iteration,
            int articlesFound,
            boolean digestComposed,
            boolean digestSaved,
            List<String> userTopics,
            Map<String, Object> stepResults) {

        log.info("Judge evaluating: iteration={}, articles={}, composed={}, saved={}",
                iteration, articlesFound, digestComposed, digestSaved);

        String system = promptFactory.buildSystemPrompt();
        String user = promptFactory.buildUserPrompt(
                iteration, articlesFound, digestComposed, digestSaved, userTopics, stepResults);

        JudgeVerdictDto verdict = chatGateway.callStructured(system, user, JudgeVerdictDto.class);
        log.info("Judge verdict: {} (score={})", verdict.verdict(), verdict.score());
        return verdict;
    }
}
