package com.example.newswithai.server.keyword.application;

import com.example.newswithai.server.keyword.domain.InterestKeyword;
import com.example.newswithai.server.keyword.domain.InterestKeywordRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** 관심 키워드 등록, 조회, 삭제의 업무 흐름을 담당한다. */
@Service
public class InterestKeywordService {
    private final InterestKeywordRepository repository;

    public InterestKeywordService(InterestKeywordRepository repository) {
        this.repository = repository;
    }

    /** 사용자별 관심 키워드를 최신 등록 순서로 반환한다. */
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public List<String> findAll(UUID ownerId) {
        return repository.findByOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(InterestKeyword::getKeyword)
                .toList();
    }

    /** 공백을 제거한 키워드를 중복 없이 저장한다. */
    @Transactional
    public String add(UUID ownerId, String keyword) {
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        if (normalizedKeyword.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "키워드는 비어 있을 수 없습니다.");
        }
        if (repository.findByOwnerIdAndKeyword(ownerId, normalizedKeyword).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 등록된 키워드입니다.");
        }
        repository.save(new InterestKeyword(ownerId, normalizedKeyword));
        return normalizedKeyword;
    }

    /** 사용자 소유의 관심 키워드를 삭제한다. */
    @Transactional
    @SuppressWarnings("null")
    public void remove(UUID ownerId, String keyword) {
        InterestKeyword interestKeyword = repository.findByOwnerIdAndKeyword(ownerId, keyword.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "키워드를 찾을 수 없습니다."));
        repository.delete(interestKeyword);
    }
}
