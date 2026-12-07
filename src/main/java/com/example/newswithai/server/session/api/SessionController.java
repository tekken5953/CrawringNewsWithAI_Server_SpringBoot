package com.example.newswithai.server.session.api;

import com.example.newswithai.server.security.SessionConstants;
import java.util.UUID;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 로그인 없이 사용할 익명 세션을 생성한다. */
@RestController
@RequestMapping("/api/v1/session")
public class SessionController {
    /** 세션을 만들고 세션 소유자 UUID를 반환한다. */
    @PostMapping
    public SessionResponse createSession(HttpServletRequest request) {
        var session = request.getSession(true);
        Object existingOwnerId = session.getAttribute(SessionConstants.OWNER_ID_ATTRIBUTE);
        UUID ownerId = existingOwnerId instanceof UUID uuid ? uuid : UUID.randomUUID();
        session.setAttribute(SessionConstants.OWNER_ID_ATTRIBUTE, ownerId);
        return new SessionResponse(ownerId);
    }

    public record SessionResponse(UUID ownerId) {
    }
}
