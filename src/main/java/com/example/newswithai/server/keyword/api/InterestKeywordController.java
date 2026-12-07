package com.example.newswithai.server.keyword.api;

import com.example.newswithai.server.keyword.application.InterestKeywordService;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 익명 세션의 소유자 UUID를 이용해 관심 키워드 API를 제공한다. */
@RestController
@RequestMapping("/api/v1/me/keywords")
public class InterestKeywordController {
    private final InterestKeywordService service;

    public InterestKeywordController(InterestKeywordService service) {
        this.service = service;
    }

    /** 현재 사용자의 관심 키워드 목록을 반환한다. */
    @GetMapping
    public List<String> getKeywords(@AuthenticationPrincipal UUID ownerId) {
        return service.findAll(ownerId);
    }

    /** 현재 사용자의 관심 키워드를 추가한다. */
    @PostMapping
    public KeywordResponse addKeyword(@AuthenticationPrincipal UUID ownerId,
                                      @RequestBody KeywordRequest request) {
        return new KeywordResponse(service.add(ownerId, request.keyword()));
    }

    /** 현재 사용자의 관심 키워드를 삭제한다. */
    @DeleteMapping("/{keyword}")
    public void removeKeyword(@AuthenticationPrincipal UUID ownerId,
                              @PathVariable String keyword) {
        service.remove(ownerId, keyword);
    }

    public record KeywordRequest(String keyword) {
    }

    public record KeywordResponse(String keyword) {
    }
}
