package com.example.newswithai.server.news.api;

import com.example.newswithai.server.news.application.NewsService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Android 앱에 뉴스 조회와 수동 수집 API를 제공한다. */
@RestController
@RequestMapping("/api/v1/news")
public class NewsController {
    private final NewsService service;

    public NewsController(NewsService service) {
        this.service = service;
    }

    @GetMapping
    /** 카테고리와 페이지 조건으로 뉴스 목록을 반환한다. */
    public Page<NewsResponse> getNews(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        return service.find(category, page, size);
    }

    @GetMapping("/{id}")
    /** 뉴스 식별자로 상세 정보와 기사 본문을 반환한다. */
    public NewsDetailResponse getNewsDetail(@PathVariable Long id) {
        return service.findDetail(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/collection/run")
    /** 관리 목적의 즉시 뉴스 수집 요청을 처리한다. */
    public CollectionResponse collectNow() {
        return new CollectionResponse(service.collectLatest());
    }

    public record CollectionResponse(int insertedCount) {
    }
}
