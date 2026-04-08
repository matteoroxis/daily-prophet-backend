package com.dailyprophet.shared.dto;

import java.util.List;
import java.util.Map;

/**
 * Structured output del JudgeService.
 * Il LLM restituisce un JSON corrispondente a questo record.
 * verdict: CONTINUE | RETRY | FINISH | FAIL
 */
public record JudgeVerdictDto(
    String verdict,
    double score,
    Map<String, Boolean> coverage,
    List<String> issues,
    List<String> recommendedActions
) {}
