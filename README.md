# NewsWithAI Server

## 패키지 역할

```text
news/api
  외부 REST 요청과 응답 DTO를 담당한다.

news/application
  뉴스 조회, 수집, 본문 저장과 같은 업무 흐름을 조합한다.

news/domain
  뉴스 엔티티와 뉴스 저장소 계약을 관리한다.

news/infrastructure/crawler
  Jsoup과 외부 HTML 선택자를 이용한 뉴스 수집을 담당한다.
```

## 뉴스 처리 흐름

```text
주기 수집 또는 수동 수집 요청
  -> NewsService
  -> NewsCrawler
  -> URL 중복 확인
  -> NewsArticle 저장

뉴스 상세 조회
  -> 저장된 본문 확인
  -> 본문이 없을 때만 원문 수집
  -> 본문 저장 후 응답 반환
```

## 작성 규칙

- 패키지는 기능과 책임을 기준으로 분리한다.
- 외부 요청은 API 계층, 업무 흐름은 application 계층, 외부 기술 연동은 infrastructure 계층에 둔다.
- 응답에는 엔티티를 직접 노출하지 않고 DTO를 사용한다.
- 코드 주석은 한국어로 작성하고 클래스와 주요 메서드의 책임을 설명한다.

Android 앱과 독립적으로 실행되는 Spring Boot 서버입니다.

## 포함 기능

- 30분 주기 Naver 뉴스 수집
- URL 기준 중복 제거
- H2 파일 DB 기본 설정
- PostgreSQL 환경변수 전환 지원
- 뉴스 페이지 조회 API
- 수동 수집 API

## 실행

Android 프로젝트의 Gradle wrapper를 복사하지 않고, IDE에서 이 폴더를 Gradle 프로젝트로 열어 실행할 수 있습니다.
Gradle이 설치되어 있다면 다음 명령을 사용합니다.

```powershell
gradle bootRun
```

API:

```text
GET  /api/v1/news?category=정치&page=0&size=20
GET  /api/v1/news/{id}
POST /api/v1/news/collection/run
GET  /api/v1/me/bookmarks
POST /api/v1/me/bookmarks/{articleId}
DELETE /api/v1/me/bookmarks/{articleId}
GET  /api/v1/me/keywords
POST /api/v1/me/keywords
DELETE /api/v1/me/keywords/{keyword}
```

북마크와 관심 키워드 API는 익명 세션의 `JSESSIONID` 쿠키를 사용한다.
먼저 세션 생성 API를 호출하면 서버가 소유자 UUID를 세션에 저장하고 쿠키를 발급한다.
이후 `JSESSIONID`가 포함된 요청만 사용자 데이터 API에 접근할 수 있다.

```text
POST /api/v1/session
Set-Cookie: JSESSIONID=...

GET /api/v1/me/keywords
Cookie: JSESSIONID=...
```

Android 클라이언트는 세션 쿠키를 요청 간 보관해야 한다.
서버 세션이 만료되면 세션 생성 API를 다시 호출해 새 UUID를 발급받는다.

```powershell
gradle bootRun
```

다음 단계에서 기사 본문 추출, AI 번역·요약, 회원 인증, 북마크 API, Flyway migration을 추가합니다.
