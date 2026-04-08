package com.dailyprophet.shared.dto;

import lombok.Builder;

import java.time.LocalDateTime;

public final class DashboardDto {

    private DashboardDto() {}

    @Builder
    public record Stats(
            long activeSourceCount,
            long articlesTodayCount,
            long articlesTotalCount,
            boolean digestAvailableToday,
            LocalDateTime lastIngestionAt
    ) {}
}
