package com.dailyprophet.api;

import com.dailyprophet.domain.model.UserInterest;
import com.dailyprophet.domain.model.UserProfile;
import com.dailyprophet.domain.model.UserSourcePreference;
import com.dailyprophet.domain.repository.FeedSourceRepository;
import com.dailyprophet.domain.repository.UserProfileRepository;
import com.dailyprophet.shared.dto.PreferenceDto;
import com.dailyprophet.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/preferences")
@RequiredArgsConstructor
public class PreferenceController {

    private final UserProfileRepository userProfileRepository;
    private final FeedSourceRepository feedSourceRepository;

    @GetMapping("/{userId}")
    public PreferenceDto.Response getPreferences(@PathVariable Long userId) {
        UserProfile user = findUserOrThrow(userId);
        return buildResponse(user);
    }

    @PutMapping("/{userId}")
    public PreferenceDto.Response updatePreferences(@PathVariable Long userId,
                                                    @RequestBody PreferenceDto.UpdateRequest request) {
        UserProfile user = findUserOrThrow(userId);

        if (request.digestLanguage() != null) user.setDigestLanguage(request.digestLanguage());
        if (request.summaryStyle() != null) user.setSummaryStyle(request.summaryStyle());
        if (request.defaultDigestTime() != null) user.setDefaultDigestTime(request.defaultDigestTime());

        if (request.interests() != null) {
            user.getInterests().clear();
            request.interests().forEach(item -> {
                UserInterest interest = UserInterest.builder()
                        .user(user)
                        .topicName(item.topicName())
                        .weight(item.weight())
                        .build();
                user.getInterests().add(interest);
            });
        }

        if (request.sourcePreferences() != null) {
            user.getSourcePreferences().clear();
            request.sourcePreferences().forEach(item -> {
                feedSourceRepository.findById(item.sourceId()).ifPresent(source -> {
                    UserSourcePreference pref = UserSourcePreference.builder()
                            .user(user)
                            .source(source)
                            .weight(item.weight())
                            .excluded(item.excluded() != null ? item.excluded() : false)
                            .build();
                    user.getSourcePreferences().add(pref);
                });
            });
        }

        UserProfile saved = userProfileRepository.save(user);
        return buildResponse(saved);
    }

    private PreferenceDto.Response buildResponse(UserProfile user) {
        List<PreferenceDto.InterestItem> interests = user.getInterests().stream()
                .map(i -> PreferenceDto.InterestItem.builder()
                        .topicName(i.getTopicName())
                        .weight(i.getWeight())
                        .build())
                .toList();

        List<PreferenceDto.SourcePreferenceItem> sourcePrefs = user.getSourcePreferences().stream()
                .map(p -> PreferenceDto.SourcePreferenceItem.builder()
                        .sourceId(p.getSource().getId())
                        .sourceName(p.getSource().getName())
                        .weight(p.getWeight())
                        .excluded(p.getExcluded())
                        .build())
                .toList();

        return PreferenceDto.Response.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .digestLanguage(user.getDigestLanguage())
                .summaryStyle(user.getSummaryStyle())
                .defaultDigestTime(user.getDefaultDigestTime())
                .interests(interests)
                .sourcePreferences(sourcePrefs)
                .build();
    }

    private UserProfile findUserOrThrow(Long userId) {
        return userProfileRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.of("UserProfile", userId));
    }
}
