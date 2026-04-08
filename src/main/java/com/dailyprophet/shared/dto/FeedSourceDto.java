package com.dailyprophet.shared.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class FeedSourceDto {

    private FeedSourceDto() {}

    /** Risposta per la lista e il dettaglio di una fonte */
    @Builder
    public record Response(
            Long id,
            String name,
            String url,
            String siteType,
            String language,
            BigDecimal trustScore,
            Boolean active,
            Integer pollFrequencyMinutes,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

    /** Request per la creazione di una nuova fonte */
    public record CreateRequest(
            @NotBlank(message = "Il nome è obbligatorio")
            String name,

            @NotBlank(message = "L'URL è obbligatorio")
            @Pattern(regexp = "https?://.+", message = "L'URL deve iniziare con http:// o https://")
            String url,

            String siteType,
            String language,
            BigDecimal trustScore,

            @Min(value = 1, message = "La frequenza di polling deve essere almeno 1 minuto")
            Integer pollFrequencyMinutes
    ) {}

    /** Request per l'aggiornamento di una fonte esistente */
    public record UpdateRequest(
            @NotBlank(message = "Il nome è obbligatorio")
            String name,

            @NotNull(message = "Lo stato attivo è obbligatorio")
            Boolean active,

            String siteType,
            String language,
            BigDecimal trustScore,

            @Min(value = 1)
            Integer pollFrequencyMinutes
    ) {}

    /** Risposta al test di un feed (parse senza salvare) */
    public record TestResponse(
            String url,
            int entriesFound,
            boolean reachable,
            String errorMessage
    ) {}
}
