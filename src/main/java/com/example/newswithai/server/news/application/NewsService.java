package com.example.newswithai.server.news.application;

import com.example.newswithai.server.news.api.NewsDetailResponse;
import com.example.newswithai.server.news.api.NewsResponse;
import com.example.newswithai.server.news.domain.NewsArticle;
import com.example.newswithai.server.news.domain.NewsArticleRepository;
import com.example.newswithai.server.news.infrastructure.crawler.NewsCrawler;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 뉴스 수집과 조회에 대한 업무 흐름을 조합한다.
 * API 계층은 이 서비스만 사용하고, 외부 수집기와 저장소의 세부 구현을 알지 않는다.
 */
@Service
public class NewsService {
    private final NewsArticleRepository repository;
    private final NewsCrawler crawler;
    private final AtomicBoolean collecting = new AtomicBoolean(false);

    public NewsService(NewsArticleRepository repository, NewsCrawler crawler) {
        this.repository = repository;
        this.crawler = crawler;
    }

    @Transactional(readOnly = true)
    /** 조건에 맞는 뉴스 목록을 최신 수집 순서로 조회한다. */
    public Page<NewsResponse> find(String category, int page, int size) {
        var pageable = PageRequest.of(page, Math.min(size, 50),
                Sort.by(Sort.Direction.DESC, "collectedAt"));
        Page<NewsArticle> articles = category == null || category.isBlank()
                ? repository.findAllByOrderByCollectedAtDesc(pageable)
                : repository.findByCategoryOrderByCollectedAtDesc(category, pageable);
        return articles.map(NewsResponse::from);
    }

    @Transactional
    /**
     * 뉴스 상세 정보를 조회한다.
     * 본문이 아직 없을 때만 원문을 수집해 저장하므로 불필요한 외부 요청을 줄인다.
     */
    @SuppressWarnings("null")
    public Optional<NewsDetailResponse> findDetail(Long id) {
        return repository.findById(id).map(article -> {
            if (article.getContent() == null || article.getContent().isBlank()) {
                String content = crawler.fetchArticleContent(article.getCanonicalUrl());
                if (!content.isBlank()) article.updateContent(content);
            }
            return NewsDetailResponse.from(article);
        });
    }

    @Transactional
    /**
     * 외부에서 최신 뉴스를 수집하고 새 주소만 저장한다.
     * 중복 실행을 막아 스케줄러와 수동 요청이 동시에 수집하지 않게 한다.
     */
    public int collectLatest() {
        if (!collecting.compareAndSet(false, true)) return 0;
        try {
            int inserted = 0;
            for (var item : crawler.crawlAll()) {
                if (repository.findByCanonicalUrl(item.url()).isEmpty()) {
                    repository.save(new NewsArticle(
                            item.url(), item.title(), item.category(), item.imageUrl()));
                    inserted++;
                }
            }
            return inserted;
        } finally {
            collecting.set(false);
        }
    }
}
