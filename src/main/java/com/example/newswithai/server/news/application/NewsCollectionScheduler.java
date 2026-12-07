package com.example.newswithai.server.news.application;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 정해진 주기마다 최신 뉴스 수집 업무를 호출한다. */
@Component
public class NewsCollectionScheduler {
    private final NewsService service;

    public NewsCollectionScheduler(NewsService service) {
        this.service = service;
    }

    @Scheduled(fixedDelayString = "${news.collection.fixed-delay-ms:3600000}")
    /** 스케줄러가 호출하는 수집 진입점이다. */
    public void collect() {
        service.collectLatest();
    }
}
