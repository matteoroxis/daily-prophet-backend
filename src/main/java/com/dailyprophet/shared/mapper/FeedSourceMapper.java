package com.dailyprophet.shared.mapper;

import com.dailyprophet.domain.model.FeedSource;
import com.dailyprophet.shared.dto.FeedSourceDto;
import org.springframework.stereotype.Component;

@Component
public class FeedSourceMapper {

    public FeedSourceDto.Response toResponse(FeedSource source) {
        return FeedSourceDto.Response.builder()
                .id(source.getId())
                .name(source.getName())
                .url(source.getUrl())
                .siteType(source.getSiteType())
                .language(source.getLanguage())
                .trustScore(source.getTrustScore())
                .active(source.getActive())
                .pollFrequencyMinutes(source.getPollFrequencyMinutes())
                .createdAt(source.getCreatedAt())
                .updatedAt(source.getUpdatedAt())
                .build();
    }

    public FeedSource toEntity(FeedSourceDto.CreateRequest request) {
        return FeedSource.builder()
                .name(request.name())
                .url(request.url())
                .siteType(request.siteType() != null ? request.siteType() : "RSS")
                .language(request.language())
                .trustScore(request.trustScore())
                .pollFrequencyMinutes(request.pollFrequencyMinutes() != null ? request.pollFrequencyMinutes() : 60)
                .build();
    }

    public void updateFromRequest(FeedSourceDto.UpdateRequest request, FeedSource source) {
        source.setName(request.name());
        source.setActive(request.active());
        if (request.siteType() != null) source.setSiteType(request.siteType());
        if (request.language() != null) source.setLanguage(request.language());
        if (request.trustScore() != null) source.setTrustScore(request.trustScore());
        if (request.pollFrequencyMinutes() != null) source.setPollFrequencyMinutes(request.pollFrequencyMinutes());
    }
}
