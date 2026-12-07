package com.example.newswithai.server.bookmark.api;

import com.example.newswithai.server.bookmark.domain.Bookmark;
import com.example.newswithai.server.news.api.NewsResponse;
import java.time.Instant;

/** 북마크 목록에서 사용하는 응답 객체다. */
public record BookmarkResponse(Long id, NewsResponse news, Instant createdAt) {
    public static BookmarkResponse from(Bookmark bookmark) {
        return new BookmarkResponse(
                bookmark.getId(),
                NewsResponse.from(bookmark.getArticle()),
                bookmark.getCreatedAt());
    }
}
