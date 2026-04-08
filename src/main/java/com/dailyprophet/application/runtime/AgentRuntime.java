package com.dailyprophet.application.runtime;

import com.dailyprophet.application.judge.JudgeService;
import com.dailyprophet.application.planning.PlannerService;
import com.dailyprophet.domain.model.*;
import com.dailyprophet.domain.repository.*;
import com.dailyprophet.infrastructure.tools.ToolRegistry;
import com.dailyprophet.infrastructure.tools.ToolResult;
import com.dailyprophet.shared.dto.JudgeVerdictDto;
import com.dailyprophet.shared.dto.PlanDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Orchestratore principale del loop agentico.
 * Ciclo: PLANNING → EXECUTING (tool calls) → EVALUATING (judge) → repeat or finish.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AgentRuntime {

    private final PlannerService plannerService;
    private final JudgeService judgeService;
    private final ToolRegistry toolRegistry;
    private final AgentRunRepository agentRunRepository;
    private final PlanStepRepository planStepRepository;
    private final ToolExecutionRepository toolExecutionRepository;
    private final JudgeEvaluationRepository judgeEvaluationRepository;

    public void execute(AgentRun run) {
        log.info("AgentRuntime starting for runId={}", run.getId());

        try {
            // 1. PLANNING
            run.setState(RunState.PLANNING);
            agentRunRepository.save(run);

            UserProfile user = run.getGoal().getUser();
            Map<String, Object> goalPayload = run.getGoal().getGoalPayload();
            int maxIterations = toInt(goalPayload.getOrDefault("maxIterations", 5));
            int maxToolCalls = toInt(goalPayload.getOrDefault("maxToolCalls", 20));

            PlanDto plan = plannerService.buildPlan(user, maxIterations, maxToolCalls);
            persistPlan(run, plan);

            // 2. EXECUTE LOOP
            run.setState(RunState.EXECUTING);
            agentRunRepository.save(run);

            Map<String, Object> runContext = new HashMap<>();
            runContext.put("userId", user.getId());

            boolean finished = false;
            for (int iteration = 1; iteration <= maxIterations && !finished; iteration++) {
                log.info("RunId={} — Iteration {}/{}", run.getId(), iteration, maxIterations);
                run.setIterationCount(iteration);

                // Execute all PENDING steps
                List<PlanStep> pending = planStepRepository.findByRunIdAndStatus(run.getId(), StepStatus.PENDING);
                for (PlanStep step : pending) {
                    if (run.getToolCallCount() >= maxToolCalls) {
                        log.warn("RunId={} — maxToolCalls ({}) reached, stopping", run.getId(), maxToolCalls);
                        break;
                    }
                    executeStep(run, step, runContext);
                    run.setToolCallCount(run.getToolCallCount() + 1);
                    agentRunRepository.save(run);
                }

                // 3. EVALUATING
                run.setState(RunState.EVALUATING);
                agentRunRepository.save(run);

                int articlesFound = toInt(runContext.getOrDefault("articles_found", 0));
                boolean digestComposed = runContext.containsKey("content_markdown");
                boolean digestSaved = runContext.containsKey("digest_id");

                List<String> topics = user.getInterests().stream()
                        .map(UserInterest::getTopicName).collect(Collectors.toList());

                JudgeVerdictDto verdict = judgeService.evaluate(
                        iteration, articlesFound, digestComposed, digestSaved, topics, runContext);

                persistJudgeEvaluation(run, iteration, verdict);

                switch (verdict.verdict()) {
                    case "FINISH" -> {
                        log.info("RunId={} — Judge says FINISH (score={})", run.getId(), verdict.score());
                        finished = true;
                    }
                    case "FAIL" -> {
                        run.setState(RunState.FAILED);
                        run.setFailureReason("Judge verdict: FAIL — " + verdict.issues());
                        run.setCompletedAt(LocalDateTime.now());
                        agentRunRepository.save(run);
                        return;
                    }
                    case "RETRY" -> {
                        log.info("RunId={} — Judge says RETRY, resetting failed steps", run.getId());
                        run.setState(RunState.RETRYING);
                        agentRunRepository.save(run);
                        resetFailedSteps(run);
                        run.setState(RunState.EXECUTING);
                        agentRunRepository.save(run);
                    }
                    default -> log.info("RunId={} — Judge says CONTINUE", run.getId());
                }
            }

            run.setState(RunState.COMPLETED);
            run.setCompletedAt(LocalDateTime.now());
            agentRunRepository.save(run);
            log.info("AgentRuntime completed for runId={}", run.getId());

        } catch (Exception e) {
            log.error("AgentRuntime fatal error for runId={}: {}", run.getId(), e.getMessage(), e);
            run.setState(RunState.FAILED);
            run.setFailureReason(e.getMessage());
            run.setCompletedAt(LocalDateTime.now());
            agentRunRepository.save(run);
        }
    }

    @Transactional
    protected List<PlanStep> persistPlan(AgentRun run, PlanDto plan) {
        List<PlanStep> steps = new ArrayList<>();
        List<PlanDto.PlanStepDto> planSteps = plan.steps();
        for (int i = 0; i < planSteps.size(); i++) {
            PlanDto.PlanStepDto dto = planSteps.get(i);
            PlanStep step = PlanStep.builder()
                    .run(run)
                    .stepOrder(i + 1)
                    .stepId(dto.id())
                    .action(dto.action())
                    .toolName(dto.toolName())
                    .successCriteria(dto.successCriteria())
                    .inputPayload(dto.inputHints())
                    .status(StepStatus.PENDING)
                    .build();
            steps.add(planStepRepository.save(step));
        }
        return steps;
    }

    private void executeStep(AgentRun run, PlanStep step, Map<String, Object> runContext) {
        log.info("RunId={} — Executing step '{}' with tool '{}'", run.getId(), step.getStepId(), step.getToolName());

        step.setStatus(StepStatus.RUNNING);
        planStepRepository.save(step);

        // Merge step inputHints with running context (allow steps to feed into next)
        Map<String, Object> input = new HashMap<>();
        if (step.getInputPayload() != null) input.putAll(step.getInputPayload());
        // propagate context values needed by tools
        input.putIfAbsent("userId", runContext.getOrDefault("userId", 1L));
        input.putIfAbsent("runId", run.getId());
        if (runContext.containsKey("article_ids")) input.putIfAbsent("article_ids", runContext.get("article_ids"));
        if (runContext.containsKey("content_markdown")) input.putIfAbsent("content_markdown", runContext.get("content_markdown"));

        long startMs = System.currentTimeMillis();
        ToolExecution toolExec = ToolExecution.builder()
                .run(run)
                .step(step)
                .toolName(step.getToolName())
                .inputPayload(input)
                .build();
        toolExecutionRepository.save(toolExec);

        ToolResult result = toolRegistry.invoke(step.getToolName(), input);
        long elapsed = System.currentTimeMillis() - startMs;

        toolExec.setCompletedAt(LocalDateTime.now());
        toolExec.setElapsedMs(elapsed);

        if (result.success()) {
            toolExec.setStatus(ToolExecutionStatus.SUCCESS);
            toolExec.setOutputPayload(result.output());
            step.setStatus(StepStatus.COMPLETED);
            step.setOutputPayload(result.output());
            // propagate output to context
            runContext.putAll(result.output());
            // map well-known output keys
            if (result.output().containsKey("articles_ingested")) {
                runContext.put("articles_found", result.output().get("articles_ingested"));
            }
        } else {
            toolExec.setStatus(ToolExecutionStatus.FAILED);
            toolExec.setErrorPayload(Map.of("message", result.error() != null ? result.error() : "unknown error"));
            step.setStatus(StepStatus.FAILED);
        }

        toolExecutionRepository.save(toolExec);
        planStepRepository.save(step);
    }

    private void persistJudgeEvaluation(AgentRun run, int iteration, JudgeVerdictDto verdict) {
        JudgeEvaluation eval = JudgeEvaluation.builder()
                .run(run)
                .iterationNo(iteration)
                .verdict(verdict.verdict())
                .score(BigDecimal.valueOf(verdict.score()))
                .issues(verdict.issues())
                .recommendedActions(verdict.recommendedActions())
                .build();
        judgeEvaluationRepository.save(eval);
    }

    private void resetFailedSteps(AgentRun run) {
        List<PlanStep> failed = planStepRepository.findByRunIdAndStatus(run.getId(), StepStatus.FAILED);
        failed.forEach(s -> s.setStatus(StepStatus.PENDING));
        planStepRepository.saveAll(failed);
    }

    private int toInt(Object val) {
        if (val instanceof Number n) return n.intValue();
        try { return Integer.parseInt(val.toString()); } catch (Exception e) { return 0; }
    }
}
