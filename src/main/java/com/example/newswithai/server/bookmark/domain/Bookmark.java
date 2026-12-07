package com.example.newswithai.server.bookmark.domain;

import com.example.newswithai.server.news.domain.NewsArticle;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;

/** 사용자가 저장한 뉴스와 저장 시각을 표현한다. */
@Entity
@Table(name = "bookmarks", uniqueConstraints = {
        @UniqueConstraint(name = "uk_bookmark_owner_article", columnNames = {"owner_id", "article_id"})
})
public class Bookmark {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 익명 세션에 할당된 데이터 소유자 식별자다. */
    private UUID ownerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private NewsArticle article;

    private Instant createdAt;

    protected Bookmark() {
    }

    public Bookmark(UUID ownerId, NewsArticle article) {
        this.ownerId = ownerId;
        this.article = article;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public UUID getOwnerId() { return ownerId; }
    public NewsArticle getArticle() { return article; }
    public Instant getCreatedAt() { return createdAt; }
}
