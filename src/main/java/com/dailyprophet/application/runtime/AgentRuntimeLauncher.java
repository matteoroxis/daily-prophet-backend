package com.dailyprophet.application.runtime;

import com.dailyprophet.domain.model.AgentRun;
import com.dailyprophet.domain.repository.AgentRunRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Lancia il runtime agentico in modo asincrono.
 * È un bean separato da GoalSubmissionService per garantire che @Async venga
 * intercettato correttamente dal proxy Spring. La self-invocation (this.method())
 * bypassa il proxy AOP, quindi @Async deve stare su un bean diverso da chi lo chiama.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AgentRuntimeLauncher {

    private final AgentRunRepository agentRunRepository;
    private final AgentRuntime agentRuntime;

    /**
     * Carica la run con JOIN FETCH (goal → user → interests) in una propria transazione
     * read-only (gestita da Spring Data), quindi avvia il loop agentico.
     * Le entità risultano detached-but-initialized: accessibili senza sessione aperta.
     */
    @Async
    public void launchAsync(Long runId) {
        log.info("Launching async agent for runId={}", runId);
        AgentRun run = agentRunRepository.findByIdWithContext(runId)
                .orElseThrow(() -> new IllegalArgumentException("AgentRun not found: " + runId));
        agentRuntime.execute(run);
    }
}
