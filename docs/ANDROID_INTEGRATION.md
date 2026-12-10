# Android 앱 연동 계약

## 연동 원칙

- 뉴스와 사용자 데이터의 원본은 서버 PostgreSQL이다.
- Android Room은 서버 데이터를 빠르게 보여주기 위한 로컬 캐시로 사용한다.
- Android에서 뉴스 크롤링을 수행하지 않고 서버 API를 호출한다.
- 세션 쿠키는 Room보다 별도 설정 저장소와 HTTP 클라이언트 쿠키 저장소로 관리한다.

## 서버 주소

| 실행 환경 | 기본 주소 |
| --- | --- |
| Android 에뮬레이터에서 로컬 서버 호출 | `http://10.0.2.2:8080` |
| 실제 기기에서 로컬 서버 호출 | 개발 PC의 같은 네트워크 주소와 `8080` 포트 |
| 배포 서버 | HTTPS를 사용하는 실제 서버 주소 |

## 익명 세션 흐름

앱 최초 실행 또는 세션 만료 시 세션 생성 API를 호출한다.

```http
POST /api/v1/session
```

응답 예시:

```json
{
  "ownerId": "4efd48a3-edd9-47c4-a0e7-c89a3b2eada4"
}
```

응답의 `Set-Cookie` 헤더에 포함된 `JSESSIONID`를 이후 요청에 함께 전송한다.

```http
Cookie: JSESSIONID=세션값
```

북마크와 관심 키워드 API가 인증 오류를 반환하면 기존 세션을 제거하고 세션 생성 API를 다시 호출한다.

## 뉴스 API

### 목록 조회

```http
GET /api/v1/news?category=정치&page=0&size=20
```

`category`는 생략할 수 있으며 `page`는 0부터 시작한다. `size`의 최대값은 50이다.

응답 예시:

```json
{
  "content": [
    {
      "id": 1,
      "url": "https://example.com/news/1",
      "title": "뉴스 제목",
      "category": "정치",
      "press": "언론사",
      "imageUrl": "https://example.com/image.jpg",
      "publishedAt": null,
      "collectedAt": "2026-12-09T00:00:00Z"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 100,
  "totalPages": 5,
  "first": true,
  "last": false
}
```

### 상세 조회

```http
GET /api/v1/news/{id}
```

응답은 목록 뉴스 정보와 수집된 원문을 함께 반환한다.

### 수동 수집

```http
POST /api/v1/news/collection/run
```

일반 사용자 앱보다는 개발·관리 용도로 사용한다.

## 사용자 데이터 API

모든 사용자 데이터 API는 `JSESSIONID` 쿠키가 필요하다.

| 기능 | 메서드 | 주소 | 본문 |
| --- | --- | --- | --- |
| 북마크 목록 | `GET` | `/api/v1/me/bookmarks` | 없음 |
| 북마크 등록 | `POST` | `/api/v1/me/bookmarks/{articleId}` | 없음 |
| 북마크 삭제 | `DELETE` | `/api/v1/me/bookmarks/{articleId}` | 없음 |
| 키워드 목록 | `GET` | `/api/v1/me/keywords` | 없음 |
| 키워드 등록 | `POST` | `/api/v1/me/keywords` | `{"keyword":"반도체"}` |
| 키워드 삭제 | `DELETE` | `/api/v1/me/keywords/{keyword}` | 없음 |

## Room 캐시 기준

- 뉴스 목록 캐시 키는 서버 `id` 또는 정규화된 `url`을 사용한다.
- `collectedAt`을 기준으로 오래된 목록을 갱신한다.
- 서버 목록 조회 성공 시 해당 카테고리 캐시를 교체하거나 페이지 단위로 병합한다.
- 북마크와 관심 키워드는 서버를 기준으로 동기화한다.
- 서버 요청 실패 시 Room 캐시를 임시로 보여줄 수 있지만, 로컬 변경을 영구적인 서버 데이터로 간주하지 않는다.
- `JSESSIONID`는 Room의 뉴스 테이블과 분리하고 DataStore 또는 영속 CookieJar에 저장한다.

## 현재 연동 범위

현재 문서는 서버 API 계약과 Android 연동 기준을 정의한다. Android 프로젝트의 네트워크 계층과 Room 코드는 별도 작업에서 수정한다.
