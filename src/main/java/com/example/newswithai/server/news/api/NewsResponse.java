package com.example.newswithai.server.news.api;

import com.example.newswithai.server.news.domain.NewsArticle;
import java.time.Instant;

/** 목록 응답에 필요한 뉴스 요약 정보다. */
public record NewsResponse(
        Long id,
        String url,
        String title,
        String category,
        String press,
        String imageUrl,
        Instant publishedAt,
        Instant collectedAt
) {
    /** 영속 객체를 외부 응답 객체로 변환한다. */
    public static NewsResponse from(NewsArticle article) {
        return new NewsResponse(
                article.getId(), article.getCanonicalUrl(), article.getTitle(),
                article.getCategory(), article.getPress(), article.getImageUrl(),
                article.getPublishedAt(), article.getCollectedAt());
    }
}
