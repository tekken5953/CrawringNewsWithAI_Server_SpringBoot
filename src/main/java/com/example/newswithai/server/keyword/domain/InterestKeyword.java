package com.example.newswithai.server.keyword.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;

/** 사용자가 등록한 관심 키워드를 표현한다. */
@Entity
@Table(name = "interest_keywords", uniqueConstraints = {
        @UniqueConstraint(name = "uk_keyword_owner_value", columnNames = {"owner_id", "keyword"})
})
public class InterestKeyword {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 익명 세션에 할당된 데이터 소유자 식별자다. */
    private UUID ownerId;

    @Column(nullable = false, length = 100)
    private String keyword;

    private Instant createdAt;

    protected InterestKeyword() {
    }

    public InterestKeyword(UUID ownerId, String keyword) {
        this.ownerId = ownerId;
        this.keyword = keyword;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public UUID getOwnerId() { return ownerId; }
    public String getKeyword() { return keyword; }
    public Instant getCreatedAt() { return createdAt; }
}
