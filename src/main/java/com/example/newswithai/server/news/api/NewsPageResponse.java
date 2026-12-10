package com.example.newswithai.server.news.api;

import java.util.List;
import org.springframework.data.domain.Page;

/** Android 클라이언트가 안정적으로 파싱할 수 있는 뉴스 페이지 응답이다. */
public record NewsPageResponse(
        List<NewsResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    /** Spring Data 페이지 객체를 외부 API 계약 객체로 변환한다. */
    public static NewsPageResponse from(Page<NewsResponse> newsPage) {
        return new NewsPageResponse(
                newsPage.getContent(),
                newsPage.getNumber(),
                newsPage.getSize(),
                newsPage.getTotalElements(),
                newsPage.getTotalPages(),
                newsPage.isFirst(),
                newsPage.isLast());
    }
}
