package com.example.newswithai.server.news.infrastructure.crawler;

import java.util.List;
import java.util.Map;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Component;

/**
 * 외부 뉴스 사이트에서 목록과 기사 본문을 수집하는 컴포넌트다.
 * 외부 사이트 접근과 HTML 선택자에 대한 책임을 이 계층에 모아
 * application 계층이 특정 수집 기술에 직접 의존하지 않도록 한다.
 */
@Component
public class NewsCrawler {
    /** 뉴스 카테고리별 목록을 제공하는 외부 주소의 공통 부분이다. */
    private static final String BASE_URL =
            "https://news.naver.com/main/main.naver?mode=LSD&mid=shm&sid1=";
    /** 외부 사이트에 전달할 클라이언트 식별 문자열이다. */
    private static final String USER_AGENT = "NewsWithAI-Server/0.1";

    /** 화면에 표시할 카테고리와 외부 사이트의 카테고리 식별자 매핑이다. */
    private static final Map<String, String> CATEGORIES = Map.of(
            "정치", "100", "경제", "101", "사회", "102",
            "생활/문화", "103", "세계", "104", "IT/과학", "105");
    /** 기사 본문을 찾기 위해 우선순위대로 시도할 HTML 선택자 목록이다. */
    private static final List<String> ARTICLE_CONTENT_SELECTORS = List.of(
            "#newsct_article", "#articleBodyContents", "#articeBody",
            "#news_content", ".article_body", "article");

    /**
     * 등록된 모든 카테고리의 최신 뉴스를 수집한다.
     * 한 카테고리의 수집 실패가 전체 결과를 중단시키지 않도록 카테고리별로 처리한다.
     */
    public List<CrawledNews> crawlAll() {
        return CATEGORIES.entrySet().stream()
                .flatMap(entry -> crawlCategory(entry.getKey(), entry.getValue()).stream())
                .toList();
    }

    /**
     * 기사 주소에서 본문 텍스트만 추출한다.
     * 본문 선택자는 언론사별 HTML 차이를 고려해 순서대로 적용한다.
     */
    public String fetchArticleContent(String url) {
        try {
            var document = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(10_000)
                    .get();
            return ARTICLE_CONTENT_SELECTORS.stream()
                    .map(document::selectFirst)
                    .filter(java.util.Objects::nonNull)
                    .map(element -> element.text().trim())
                    .filter(content -> !content.isBlank())
                    .findFirst()
                    .orElse("");
        } catch (Exception ignored) {
            return "";
        }
    }

    /**
     * 하나의 카테고리 페이지에서 뉴스 목록을 추출한다.
     */
    private List<CrawledNews> crawlCategory(String category, String categoryId) {
        try {
            var document = Jsoup.connect(BASE_URL + categoryId)
                    .userAgent(USER_AGENT)
                    .timeout(10_000)
                    .get();
            return document.select(".sa_item_inner").stream()
                    .map(element -> {
                        var title = element.selectFirst(".sa_text_title");
                        if (title == null || title.absUrl("href").isBlank()) return null;
                        var image = element.selectFirst(".sa_thumb_link img");
                        return new CrawledNews(
                                title.absUrl("href"),
                                title.text(),
                                category,
                                image == null ? null : image.absUrl("src"));
                    })
                    .filter(java.util.Objects::nonNull)
                    .toList();
        } catch (Exception ignored) {
            return List.of();
        }
    }

    /** 수집 과정에서 저장 계층으로 전달하는 뉴스 원본 데이터다. */
    public record CrawledNews(String url, String title, String category, String imageUrl) {
    }
}
