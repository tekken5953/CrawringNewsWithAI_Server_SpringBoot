package com.example.newswithai.server.bookmark.api;

import com.example.newswithai.server.bookmark.application.BookmarkService;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 익명 세션의 소유자 UUID를 이용해 북마크 API를 제공한다. */
@RestController
@RequestMapping("/api/v1/me/bookmarks")
public class BookmarkController {
    private final BookmarkService service;

    public BookmarkController(BookmarkService service) {
        this.service = service;
    }

    /** 현재 사용자의 북마크 목록을 반환한다. */
    @GetMapping
    public List<BookmarkResponse> getBookmarks(@AuthenticationPrincipal UUID ownerId) {
        return service.findAll(ownerId);
    }

    /** 현재 사용자의 북마크를 추가한다. */
    @PostMapping("/{articleId}")
    public BookmarkResponse addBookmark(@AuthenticationPrincipal UUID ownerId,
                                        @PathVariable Long articleId) {
        return service.add(ownerId, articleId);
    }

    /** 현재 사용자의 북마크를 삭제한다. */
    @DeleteMapping("/{articleId}")
    public void removeBookmark(@AuthenticationPrincipal UUID ownerId,
                               @PathVariable Long articleId) {
        service.remove(ownerId, articleId);
    }
}
