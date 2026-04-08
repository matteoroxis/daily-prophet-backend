package com.dailyprophet.api;

import com.dailyprophet.application.feed.FeedIngestionService;
import com.dailyprophet.domain.model.FeedSource;
import com.dailyprophet.domain.repository.FeedSourceRepository;
import com.dailyprophet.infrastructure.rss.FeedFetchException;
import com.dailyprophet.shared.dto.FeedSourceDto;
import com.dailyprophet.shared.exception.ResourceNotFoundException;
import com.dailyprophet.shared.mapper.FeedSourceMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/sources")
@RequiredArgsConstructor
public class SourceController {

    private final FeedSourceRepository feedSourceRepository;
    private final FeedIngestionService feedIngestionService;
    private final FeedSourceMapper mapper;

    @GetMapping
    public List<FeedSourceDto.Response> listSources() {
        return feedSourceRepository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public FeedSourceDto.Response getSource(@PathVariable Long id) {
        return mapper.toResponse(findSourceOrThrow(id));
    }

    @PostMapping
    public ResponseEntity<FeedSourceDto.Response> createSource(@Valid @RequestBody FeedSourceDto.CreateRequest request) {
        FeedSource source = mapper.toEntity(request);
        FeedSource saved = feedSourceRepository.save(source);
        return ResponseEntity
                .created(URI.create("/api/sources/" + saved.getId()))
                .body(mapper.toResponse(saved));
    }

    @PutMapping("/{id}")
    public FeedSourceDto.Response updateSource(@PathVariable Long id,
                                               @Valid @RequestBody FeedSourceDto.UpdateRequest request) {
        FeedSource source = findSourceOrThrow(id);
        mapper.updateFromRequest(request, source);
        return mapper.toResponse(feedSourceRepository.save(source));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSource(@PathVariable Long id) {
        findSourceOrThrow(id);
        feedSourceRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/test")
    public FeedSourceDto.TestResponse testSource(@PathVariable Long id) {
        FeedSource source = findSourceOrThrow(id);
        try {
            int entries = feedIngestionService.testFeed(source.getUrl());
            return new FeedSourceDto.TestResponse(source.getUrl(), entries, true, null);
        } catch (FeedFetchException e) {
            return new FeedSourceDto.TestResponse(source.getUrl(), 0, false, e.getMessage());
        }
    }

    @PostMapping("/test-url")
    public FeedSourceDto.TestResponse testUrl(@RequestParam String url) {
        try {
            int entries = feedIngestionService.testFeed(url);
            return new FeedSourceDto.TestResponse(url, entries, true, null);
        } catch (FeedFetchException e) {
            return new FeedSourceDto.TestResponse(url, 0, false, e.getMessage());
        }
    }

    private FeedSource findSourceOrThrow(Long id) {
        return feedSourceRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("FeedSource", id));
    }
}
