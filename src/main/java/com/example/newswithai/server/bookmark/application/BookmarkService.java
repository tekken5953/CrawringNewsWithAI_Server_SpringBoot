package com.example.newswithai.server.bookmark.application;

import com.example.newswithai.server.bookmark.api.BookmarkResponse;
import com.example.newswithai.server.bookmark.domain.Bookmark;
import com.example.newswithai.server.bookmark.domain.BookmarkRepository;
import com.example.newswithai.server.news.domain.NewsArticle;
import com.example.newswithai.server.news.domain.NewsArticleRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** 북마크 등록, 조회, 삭제의 업무 흐름을 담당한다. */
@Service
public class BookmarkService {
    private final BookmarkRepository bookmarkRepository;
    private final NewsArticleRepository articleRepository;

    public BookmarkService(BookmarkRepository bookmarkRepository,
                           NewsArticleRepository articleRepository) {
        this.bookmarkRepository = bookmarkRepository;
        this.articleRepository = articleRepository;
    }

    /** 사용자별 북마크를 저장된 최신 순서로 반환한다. */
    @Transactional(readOnly = true)
    public List<BookmarkResponse> findAll(UUID ownerId) {
        return bookmarkRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(BookmarkResponse::from)
                .toList();
    }

    /** 뉴스가 존재하고 중복 북마크가 아닐 때 북마크를 저장한다. */
    @Transactional
    @SuppressWarnings("null")
    public BookmarkResponse add(UUID ownerId, Long articleId) {
        if (bookmarkRepository.findByOwnerIdAndArticleId(ownerId, articleId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 저장된 북마크입니다.");
        }
        NewsArticle article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "뉴스를 찾을 수 없습니다."));
        return BookmarkResponse.from(bookmarkRepository.save(new Bookmark(ownerId, article)));
    }

    /** 사용자 소유의 북마크만 삭제한다. */
    @Transactional
    @SuppressWarnings("null")
    public void remove(UUID ownerId, Long articleId) {
        Bookmark bookmark = bookmarkRepository.findByOwnerIdAndArticleId(ownerId, articleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "북마크를 찾을 수 없습니다."));
        bookmarkRepository.delete(bookmark);
    }
}
