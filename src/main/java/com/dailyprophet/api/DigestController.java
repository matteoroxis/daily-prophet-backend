package com.dailyprophet.api;

import com.dailyprophet.domain.model.DailyDigest;
import com.dailyprophet.domain.repository.DailyDigestRepository;
import com.dailyprophet.shared.dto.DigestDto;
import com.dailyprophet.shared.exception.ResourceNotFoundException;
import com.dailyprophet.shared.mapper.DigestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/digests")
@RequiredArgsConstructor
public class DigestController {

    private final DailyDigestRepository dailyDigestRepository;
    private final DigestMapper mapper;

    @GetMapping("/today")
    public Optional<DigestDto.Detail> getTodayDigest(@RequestParam(defaultValue = "1") Long userId) {
        return dailyDigestRepository.findByUserIdAndDigestDate(userId, LocalDate.now())
                .map(mapper::toDetail);
    }

    @GetMapping("/history")
    public List<DigestDto.Summary> getDigestHistory(
            @RequestParam(defaultValue = "1") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100));
        Page<DailyDigest> result = dailyDigestRepository.findByUserIdOrderByDigestDateDesc(userId, pageable);
        return result.stream().map(mapper::toSummary).toList();
    }

    @GetMapping("/{id}")
    public DigestDto.Detail getDigest(@PathVariable Long id) {
        return dailyDigestRepository.findById(id)
                .map(mapper::toDetail)
                .orElseThrow(() -> ResourceNotFoundException.of("DailyDigest", id));
    }
}
