package com.dailyprophet.shared.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record GoalRequestDto(
    @NotNull @Positive Long userId,
    boolean forceRefresh,
    @Positive int maxIterations,
    @Positive int maxToolCalls
) {
    public GoalRequestDto {
        if (maxIterations <= 0) maxIterations = 5;
        if (maxToolCalls <= 0) maxToolCalls = 20;
    }
}
