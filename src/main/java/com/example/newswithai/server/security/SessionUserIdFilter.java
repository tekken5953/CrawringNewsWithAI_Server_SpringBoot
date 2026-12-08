package com.example.newswithai.server.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** 세션에 저장된 익명 UUID를 인증 주체로 변환한다. */
@Component
public class SessionUserIdFilter extends OncePerRequestFilter {
    /** 유효한 익명 세션이 있을 때만 SecurityContext에 사용자를 등록한다. */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        var session = request.getSession(false);
        if (session != null) {
            Object ownerId = session.getAttribute(SessionConstants.OWNER_ID_ATTRIBUTE);
            if (ownerId instanceof UUID uuid) {
                var authentication = new UsernamePasswordAuthenticationToken(
                        uuid, null, List.of());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        filterChain.doFilter(request, response);
    }
}
