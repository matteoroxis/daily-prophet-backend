package com.dailyprophet.domain.repository;

import com.dailyprophet.domain.model.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    boolean existsByHashSignature(String hashSignature);

    Optional<Article> findBySourceIdAndArticleUrl(Long sourceId, String articleUrl);

    @Query("SELECT a FROM Article a WHERE a.fetchedAt >= :since ORDER BY a.fetchedAt DESC")
    Page<Article> findRecentArticles(@Param("since") LocalDateTime since, Pageable pageable);

    @Query("SELECT COUNT(a) FROM Article a WHERE a.fetchedAt >= :since")
    long countArticlesFetchedSince(@Param("since") LocalDateTime since);
}
