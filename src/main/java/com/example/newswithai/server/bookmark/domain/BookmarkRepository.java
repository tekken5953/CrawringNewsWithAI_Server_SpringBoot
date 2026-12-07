package com.example.newswithai.server.bookmark.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** 사용자별 북마크의 저장과 조회를 담당한다. */
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {
    List<Bookmark> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);
    Optional<Bookmark> findByOwnerIdAndArticleId(UUID ownerId, Long articleId);
}
