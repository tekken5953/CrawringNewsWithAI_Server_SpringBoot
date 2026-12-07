package com.example.newswithai.server.keyword.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** 사용자별 관심 키워드의 저장과 조회를 담당한다. */
public interface InterestKeywordRepository extends JpaRepository<InterestKeyword, Long> {
    List<InterestKeyword> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);
    Optional<InterestKeyword> findByOwnerIdAndKeyword(UUID ownerId, String keyword);
}
