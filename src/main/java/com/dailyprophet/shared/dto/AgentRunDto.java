package com.dailyprophet.shared.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AgentRunDto(
    Long id,
    Long goalId,
    String goalType,
    String state,
    int iterationCount,
    int toolCallCount,
    int tokenUsageTotal,
    LocalDateTime startedAt,
    LocalDateTime completedAt,
    String failureReason,
    List<RunStepDto> steps,
    List<ToolExecutionDto> toolExecutions,
    List<JudgeEvaluationDto> judgeEvaluations
) {

    public record RunStepDto(
        Long id,
        String stepId,
        String action,
        String toolName,
        String status,
        String successCriteria
    ) {}

    public record ToolExecutionDto(
        Long id,
        String toolName,
        String status,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        Long elapsedMs,
        Integer costTokens
    ) {}

    public record JudgeEvaluationDto(
        Long id,
        int iterationNo,
        String verdict,
        double score,
        List<String> issues
    ) {}
}
