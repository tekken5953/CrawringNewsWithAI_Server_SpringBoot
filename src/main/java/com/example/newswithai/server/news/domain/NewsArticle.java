package com.example.newswithai.server.news.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * 서버가 보관하는 뉴스의 영속 도메인 객체다.
 * 목록 정보와 필요 시 수집되는 기사 본문을 함께 관리한다.
 */
@Entity
@Table(name = "news_articles")
public class NewsArticle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    /** 서버 내부에서 사용하는 뉴스 식별자다. */
    private Long id;

    @Column(nullable = false, unique = true, length = 1000)
    /** 중복 수집을 판단하는 정규화된 기사 주소다. */
    private String canonicalUrl;

    @Column(nullable = false, length = 500)
    /** 뉴스 제목이다. */
    private String title;

    @Column(nullable = false, length = 100)
    /** 서버에서 분류한 뉴스 카테고리다. */
    private String category;

    @Column(length = 200)
    /** 기사를 작성한 언론사 이름이다. */
    private String press;

    @Column(length = 1000)
    /** 목록에 표시할 대표 이미지 주소다. */
    private String imageUrl;

    @Column(columnDefinition = "TEXT")
    /** 상세 조회 시 수집한 원문 본문이다. */
    private String content;

    /** 원문에 기록된 기사 발행 시각이다. */
    private Instant publishedAt;

    @Column(nullable = false)
    /** 서버가 해당 뉴스를 수집한 시각이다. */
    private Instant collectedAt;

    protected NewsArticle() {
    }

    /** 수집된 목록 정보로 새로운 뉴스 객체를 만든다. */
    public NewsArticle(String canonicalUrl, String title, String category, String imageUrl) {
        this.canonicalUrl = canonicalUrl;
        this.title = title;
        this.category = category;
        this.imageUrl = imageUrl;
        this.collectedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getCanonicalUrl() { return canonicalUrl; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getPress() { return press; }
    public String getImageUrl() { return imageUrl; }
    public String getContent() { return content; }
    public Instant getPublishedAt() { return publishedAt; }
    public Instant getCollectedAt() { return collectedAt; }
    /** 상세 조회 시 수집한 기사 본문을 저장한다. */
    public void updateContent(String content) { this.content = content; }
}
