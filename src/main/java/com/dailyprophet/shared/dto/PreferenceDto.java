package com.dailyprophet.shared.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

public final class PreferenceDto {

    private PreferenceDto() {}

    @Builder
    public record Response(
            Long userId,
            String username,
            String digestLanguage,
            String summaryStyle,
            String defaultDigestTime,
            List<InterestItem> interests,
            List<SourcePreferenceItem> sourcePreferences
    ) {}

    public record UpdateRequest(
            String digestLanguage,
            String summaryStyle,
            String defaultDigestTime,
            List<InterestItem> interests,
            List<SourcePreferenceItem> sourcePreferences
    ) {}

    @Builder
    public record InterestItem(
            @NotBlank String topicName,
            @DecimalMin("0.0") @DecimalMax("10.0") BigDecimal weight
    ) {}

    @Builder
    public record SourcePreferenceItem(
            Long sourceId,
            String sourceName,
            @DecimalMin("0.0") @DecimalMax("10.0") BigDecimal weight,
            Boolean excluded
    ) {}
}
