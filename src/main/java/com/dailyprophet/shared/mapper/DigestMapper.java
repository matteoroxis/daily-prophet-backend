package com.dailyprophet.shared.mapper;

import com.dailyprophet.domain.model.DailyDigest;
import com.dailyprophet.domain.model.DigestArticle;
import com.dailyprophet.shared.dto.DigestDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DigestMapper {

    public DigestDto.Summary toSummary(DailyDigest digest) {
        return DigestDto.Summary.builder()
                .id(digest.getId())
                .userId(digest.getUser().getId())
                .digestDate(digest.getDigestDate())
                .title(digest.getTitle())
                .status(digest.getStatus())
                .createdAt(digest.getCreatedAt())
                .articleCount(digest.getDigestArticles().size())
                .build();
    }

    public DigestDto.Detail toDetail(DailyDigest digest) {
        List<DigestDto.DigestArticleItem> articles = digest.getDigestArticles().stream()
                .map(this::toArticleItem)
                .toList();
        return DigestDto.Detail.builder()
                .id(digest.getId())
                .userId(digest.getUser().getId())
                .digestDate(digest.getDigestDate())
                .title(digest.getTitle())
                .contentMarkdown(digest.getContentMarkdown())
                .contentHtml(digest.getContentHtml())
                .status(digest.getStatus())
                .createdAt(digest.getCreatedAt())
                .articles(articles)
                .build();
    }

    public DigestDto.DigestArticleItem toArticleItem(DigestArticle da) {
        return DigestDto.DigestArticleItem.builder()
                .articleId(da.getArticle().getId())
                .rankPosition(da.getRankPosition())
                .title(da.getArticle().getTitle())
                .articleUrl(da.getArticle().getArticleUrl())
                .sourceName(da.getArticle().getSource().getName())
                .summary(da.getArticle().getSummary())
                .rationale(da.getRationale())
                .build();
    }
}
