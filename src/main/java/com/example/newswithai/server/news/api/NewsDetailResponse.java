package com.example.newswithai.server.news.api;

import com.example.newswithai.server.news.domain.NewsArticle;

/** 목록 정보와 수집된 기사 본문을 함께 담는 상세 응답이다. */
public record NewsDetailResponse(NewsResponse news, String content) {
    /** 영속 객체를 상세 응답 객체로 변환한다. */
    public static NewsDetailResponse from(NewsArticle article) {
        return new NewsDetailResponse(NewsResponse.from(article), article.getContent());
    }
}
