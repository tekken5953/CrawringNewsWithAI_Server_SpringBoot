package com.example.newswithai.server.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.http.SessionCreationPolicy;

/** 익명 세션 인증과 API 접근 규칙을 설정한다. */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    /** 뉴스 조회는 공개하고 사용자 데이터 API는 인증 사용자만 허용한다. */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SessionUserIdFilter sessionUserIdFilter) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/v1/session").permitAll()
                        .requestMatchers("/api/v1/me/**").authenticated()
                        .anyRequest().permitAll())
                .addFilterBefore(sessionUserIdFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
