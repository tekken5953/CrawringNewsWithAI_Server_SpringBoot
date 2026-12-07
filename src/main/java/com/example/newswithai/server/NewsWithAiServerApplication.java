package com.example.newswithai.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
/**
 * NewsWithAI 서버의 시작점이다.
 * 스프링 컴포넌트 검색과 주기적인 뉴스 수집 기능을 함께 활성화한다.
 */
public class NewsWithAiServerApplication {
    /**
     * 서버 애플리케이션을 실행한다.
     */
    public static void main(String[] args) {
        SpringApplication.run(NewsWithAiServerApplication.class, args);
    }
}
