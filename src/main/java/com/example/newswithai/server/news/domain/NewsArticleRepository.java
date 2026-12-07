package com.example.newswithai.server.news.domain;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/** 뉴스 도메인의 조회와 저장을 담당하는 저장소다. */
public interface NewsArticleRepository extends JpaRepository<NewsArticle, Long> {
    Optional<NewsArticle> findByCanonicalUrl(String canonicalUrl);
    Page<NewsArticle> findByCategoryOrderByCollectedAtDesc(String category, Pageable pageable);
    Page<NewsArticle> findAllByOrderByCollectedAtDesc(Pageable pageable);
}
