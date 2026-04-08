package com.dailyprophet.api;

import com.dailyprophet.application.runtime.GoalSubmissionService;
import com.dailyprophet.shared.dto.GoalRequestDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Map;

/**
 * POST /api/goals/morning-digest — avvia un'esecuzione agentica per il digest mattutino.
 * Ritorna immediatamente 202 Accepted con il run ID (l'esecuzione è asincrona).
 */
@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalSubmissionService goalSubmissionService;

    @PostMapping("/morning-digest")
    public ResponseEntity<Map<String, Object>> submitMorningDigest(
            @Valid @RequestBody GoalRequestDto request,
            UriComponentsBuilder ucb) {

        Long runId = goalSubmissionService.submitMorningDigest(
                request.userId(),
                request.forceRefresh(),
                request.maxIterations(),
                request.maxToolCalls()
        );

        URI location = ucb.path("/api/runs/{id}").buildAndExpand(runId).toUri();
        return ResponseEntity.accepted()
                .location(location)
                .body(Map.of("runId", runId, "status", "PENDING"));
    }
}
