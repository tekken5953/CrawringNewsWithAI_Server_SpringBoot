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

- 1시간 주기 Naver 뉴스 수집
- URL 기준 중복 제거
- H2 파일 DB 기본 설정
- PostgreSQL 환경변수 전환 지원
- 뉴스 페이지 조회 API
- 수동 수집 API

## 실행

기본 프로필은 PostgreSQL입니다. PostgreSQL이 로컬에서 실행 중이어야 합니다.

```powershell
docker compose up -d postgres
```

서버는 IDE에서 이 폴더를 Gradle 프로젝트로 열어 실행할 수 있습니다.
Gradle이 설치되어 있다면 다음 명령을 사용합니다.

```powershell
gradle bootRun
```

H2 파일 DB가 필요할 때만 다음처럼 프로필을 바꿉니다.

```powershell
gradle bootRun --args='--spring.profiles.active=h2'
```

PostgreSQL 접속 정보는 `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` 환경변수로 변경할 수 있습니다.

## 데이터베이스 Migration

데이터베이스 구조는 Flyway Migration 파일로 관리합니다.

```text
src/main/resources/db/migration/
├─ V1__create_initial_schema.sql
└─ V2__변경내용.sql
```

새로운 테이블이나 컬럼을 추가할 때는 이미 적용된 파일을 수정하지 않고 새로운 버전 파일을 추가합니다. 서버가 시작되면 Flyway가 미적용 파일을 순서대로 실행하고 `flyway_schema_history` 테이블에 적용 이력을 저장합니다.

현재 PostgreSQL과 H2 프로필은 기존 개발 DB를 초기 기준 버전으로 편입할 수 있도록 `baseline-on-migrate`를 사용합니다. 운영 환경에서는 대상 DB를 확인한 후 명시적으로 기준 버전을 설정하는 것을 권장합니다.

Hibernate는 엔티티와 DB 스키마가 일치하는지만 검사하도록 `ddl-auto: validate`를 사용합니다. 따라서 엔티티 변경만으로 DB 구조가 자동 변경되지 않습니다.

API:

```text
POST /api/v1/session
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

Android 앱 연동 규칙은 [docs/ANDROID_INTEGRATION.md](docs/ANDROID_INTEGRATION.md)에서 관리한다.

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

AI 번역·요약은 후순위로 보류하고, 현재는 Android 앱의 API·세션·Room 캐시 연동을 우선한다.
