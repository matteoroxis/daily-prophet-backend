package com.dailyprophet.api;

import com.dailyprophet.domain.repository.ArticleRepository;
import com.dailyprophet.domain.repository.DailyDigestRepository;
import com.dailyprophet.domain.repository.FeedSourceRepository;
import com.dailyprophet.shared.dto.DashboardDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final FeedSourceRepository feedSourceRepository;
    private final ArticleRepository articleRepository;
    private final DailyDigestRepository dailyDigestRepository;

    @GetMapping("/stats")
    public DashboardDto.Stats getStats(@RequestParam(defaultValue = "1") Long userId) {
        long activeSources = feedSourceRepository.findByActiveTrue().size();
        long articlesTotal = articleRepository.count();
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        long articlesToday = articleRepository.countArticlesFetchedSince(startOfDay);
        boolean digestToday = dailyDigestRepository.findByUserIdAndDigestDate(userId, LocalDate.now()).isPresent();

        return DashboardDto.Stats.builder()
                .activeSourceCount(activeSources)
                .articlesTodayCount(articlesToday)
                .articlesTotalCount(articlesTotal)
                .digestAvailableToday(digestToday)
                .lastIngestionAt(null)
                .build();
    }
}
