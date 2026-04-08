package com.dailyprophet.shared.dto;

import java.util.List;
import java.util.Map;

/**
 * Structured output del PlannerService.
 * Il LLM restituisce un JSON corrispondente a questo record.
 */
public record PlanDto(
    String objective,
    List<String> assumptions,
    List<PlanStepDto> steps,
    StopConditionsDto stopConditions
) {

    public record PlanStepDto(
        String id,
        String action,
        String toolName,
        String successCriteria,
        Map<String, Object> inputHints
    ) {}

    public record StopConditionsDto(
        int maxIterations,
        int maxToolCalls,
        int maxElapsedSeconds
    ) {}
}
