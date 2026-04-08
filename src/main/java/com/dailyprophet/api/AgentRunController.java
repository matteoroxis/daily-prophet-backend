package com.dailyprophet.api;

import com.dailyprophet.domain.model.AgentRun;
import com.dailyprophet.domain.model.RunState;
import com.dailyprophet.domain.repository.AgentRunRepository;
import com.dailyprophet.shared.dto.AgentRunDto;
import com.dailyprophet.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * API per monitorare le run agentiche.
 *
 * GET  /api/runs/{id}          — dettaglio run
 * GET  /api/runs/{id}/steps    — step del piano
 * GET  /api/runs/{id}/tools    — esecuzioni tool
 * GET  /api/runs/{id}/judge    — verdetti judge
 * POST /api/runs/{id}/abort    — marca la run come ABORTED
 * GET  /api/runs?userId=1      — lista run dell'utente
 */
@RestController
@RequestMapping("/api/runs")
@RequiredArgsConstructor
public class AgentRunController {

    private final AgentRunRepository agentRunRepository;

    @GetMapping("/{id}")
    public AgentRunDto getRunDetail(@PathVariable Long id) {
        AgentRun run = agentRunRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AgentRun not found: " + id));
        return toDto(run, true);
    }

    @GetMapping("/{id}/steps")
    public List<AgentRunDto.RunStepDto> getSteps(@PathVariable Long id) {
        AgentRun run = agentRunRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AgentRun not found: " + id));
        return run.getPlanSteps().stream()
                .map(s -> new AgentRunDto.RunStepDto(
                        s.getId(), s.getStepId(), s.getAction(),
                        s.getToolName(), s.getStatus().name(), s.getSuccessCriteria()))
                .toList();
    }

    @GetMapping("/{id}/tools")
    public List<AgentRunDto.ToolExecutionDto> getToolExecutions(@PathVariable Long id) {
        AgentRun run = agentRunRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AgentRun not found: " + id));
        return run.getToolExecutions().stream()
                .map(te -> new AgentRunDto.ToolExecutionDto(
                        te.getId(), te.getToolName(), te.getStatus().name(),
                        te.getStartedAt(), te.getCompletedAt(), te.getElapsedMs(), te.getCostTokens()))
                .toList();
    }

    @GetMapping("/{id}/judge")
    public List<AgentRunDto.JudgeEvaluationDto> getJudgeEvaluations(@PathVariable Long id) {
        AgentRun run = agentRunRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AgentRun not found: " + id));
        return run.getJudgeEvaluations().stream()
                .map(je -> new AgentRunDto.JudgeEvaluationDto(
                        je.getId(), je.getIterationNo(), je.getVerdict(),
                        je.getScore() != null ? je.getScore().doubleValue() : 0.0,
                        je.getIssues()))
                .toList();
    }

    @PostMapping("/{id}/abort")
    public ResponseEntity<Map<String, Object>> abortRun(@PathVariable Long id) {
        AgentRun run = agentRunRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AgentRun not found: " + id));
        if (run.getState() == RunState.COMPLETED || run.getState() == RunState.FAILED
                || run.getState() == RunState.ABORTED) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Run already in terminal state: " + run.getState()));
        }
        run.setState(RunState.ABORTED);
        agentRunRepository.save(run);
        return ResponseEntity.ok(Map.of("runId", id, "state", "ABORTED"));
    }

    @GetMapping
    public List<AgentRunDto> listRunsForUser(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AgentRun> runs = agentRunRepository
                .findByGoal_User_IdOrderByStartedAtDesc(userId, PageRequest.of(page, size));
        return runs.stream().map(r -> toDto(r, false)).toList();
    }

    private AgentRunDto toDto(AgentRun run, boolean includeDetails) {
        List<AgentRunDto.RunStepDto> steps = includeDetails
                ? run.getPlanSteps().stream().map(s -> new AgentRunDto.RunStepDto(
                        s.getId(), s.getStepId(), s.getAction(),
                        s.getToolName(), s.getStatus().name(), s.getSuccessCriteria())).toList()
                : null;

        List<AgentRunDto.ToolExecutionDto> tools = includeDetails
                ? run.getToolExecutions().stream().map(te -> new AgentRunDto.ToolExecutionDto(
                        te.getId(), te.getToolName(), te.getStatus().name(),
                        te.getStartedAt(), te.getCompletedAt(), te.getElapsedMs(), te.getCostTokens())).toList()
                : null;

        List<AgentRunDto.JudgeEvaluationDto> judges = includeDetails
                ? run.getJudgeEvaluations().stream().map(je -> new AgentRunDto.JudgeEvaluationDto(
                        je.getId(), je.getIterationNo(), je.getVerdict(),
                        je.getScore() != null ? je.getScore().doubleValue() : 0.0,
                        je.getIssues())).toList()
                : null;

        return new AgentRunDto(
                run.getId(),
                run.getGoal().getId(),
                run.getGoal().getGoalType(),
                run.getState().name(),
                run.getIterationCount(),
                run.getToolCallCount(),
                run.getTokenUsageTotal(),
                run.getStartedAt(),
                run.getCompletedAt(),
                run.getFailureReason(),
                steps, tools, judges
        );
    }
}
