package com.dailyprophet.application.runtime;

import com.dailyprophet.domain.model.*;
import com.dailyprophet.domain.repository.AgentGoalRepository;
import com.dailyprophet.domain.repository.AgentRunRepository;
import com.dailyprophet.domain.repository.UserProfileRepository;
import com.dailyprophet.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * Crea un AgentGoal + AgentRun e lancia l'esecuzione asincrona del runtime.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GoalSubmissionService {

    private final AgentGoalRepository goalRepository;
    private final AgentRunRepository runRepository;
    private final UserProfileRepository userProfileRepository;
    private final AgentRuntimeLauncher agentRuntimeLauncher;

    /**
     * Crea il goal e la run, poi avvia il loop agentico in modo asincrono.
     *
     * @return ID della run appena creata (ritornato immediatamente al chiamante)
     */
    @Transactional
    public Long submitMorningDigest(Long userId, boolean forceRefresh, int maxIterations, int maxToolCalls) {
        UserProfile user = userProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile not found: " + userId));

        Map<String, Object> payload = Map.of(
                "forceRefresh", forceRefresh,
                "maxIterations", maxIterations,
                "maxToolCalls", maxToolCalls
        );

        AgentGoal goal = AgentGoal.builder()
                .user(user)
                .goalType("MORNING_DIGEST")
                .goalPayload(payload)
                .build();
        goal = goalRepository.save(goal);

        AgentRun run = AgentRun.builder()
                .goal(goal)
                .state(RunState.PENDING)
                .build();
        run = runRepository.save(run);

        Long runId = run.getId();
        log.info("Submitted MORNING_DIGEST goal for userId={}, runId={}", userId, runId);

        agentRuntimeLauncher.launchAsync(runId);
        return runId;
    }

    /**
     * Trigger usato dallo scheduler per il goal mattutino giornaliero (utente id=1).
     */
    public void submitScheduledMorningDigest() {
        log.info("Scheduled morning digest trigger for userId=1");
        submitMorningDigest(1L, false, 5, 20);
    }
}
