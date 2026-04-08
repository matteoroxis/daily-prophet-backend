package com.dailyprophet.application.planning;

import com.dailyprophet.domain.model.UserProfile;
import com.dailyprophet.infrastructure.ai.SpringAiChatGateway;
import com.dailyprophet.shared.dto.PlanDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Genera il piano di esecuzione chiamando il LLM con structured output.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PlannerService {

    private final SpringAiChatGateway chatGateway;
    private final PlanningPromptFactory promptFactory;

    public PlanDto buildPlan(UserProfile user, int maxIterations, int maxToolCalls) {
        log.info("Building plan for userId={}", user.getId());
        String system = promptFactory.buildSystemPrompt();
        String user_ = promptFactory.buildUserPrompt(user, maxIterations, maxToolCalls);

        PlanDto plan = chatGateway.callStructured(system, user_, PlanDto.class);
        log.info("Plan generated: objective='{}', steps={}", plan.objective(), plan.steps().size());
        return plan;
    }
}
