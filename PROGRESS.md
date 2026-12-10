# NewsWithAI Server 진행 기록

## 목표

Android 앱과 분리된 Spring Boot 서버에서 뉴스 수집, 저장, AI 처리, 사용자 기능을 제공한다.

## 완료된 작업

### 기반 및 구조

- [✓] 독립 Spring Boot 프로젝트 및 Java 17 설정
- [✓] H2 기본 DB와 PostgreSQL 전환 설정
- [✓] 기능 중심 패키지 구조 구성
- [✓] API, application, domain, infrastructure 계층 분리
- [✓] 주요 클래스와 메서드에 한국어 주석 추가

### 뉴스 수집 및 API

- [✓] Jsoup 기반 카테고리별 뉴스 수집
- [✓] URL 기준 중복 제거
- [✓] 1시간 주기 자동 수집
- [✓] 뉴스 목록·상세 조회 API
- [✓] 기사 본문 수집 및 저장
- [✓] 수동 수집 실행 API
- [✓] 목록·상세 응답 DTO 분리

### 사용자 데이터 및 세션

- [✓] 익명 세션 생성 API
- [✓] 세션 기반 소유자 UUID 인증
- [✓] 북마크 조회·등록·삭제 API
- [✓] 관심 키워드 조회·등록·삭제 API
- [✓] 북마크·키워드의 `owner_id` 구분자 적용

### 문서화

- [✓] README에 패키지 역할과 처리 흐름 정리
- [✓] API 사용 방식과 세션 처리 방식 정리

## 다음 작업

### 1. PostgreSQL 전환

- [✓] 로컬 PostgreSQL 실행 확인
- [✓] PostgreSQL 연결 프로필 추가
- [✓] H2 설정을 개발 보조 프로필로 분리
- [✓] PostgreSQL 로컬 실행용 Docker Compose 추가

### 2. 데이터베이스 안정화

- [✓] Flyway migration 의존성 및 실행 설정 추가
- [✓] 뉴스·북마크·키워드 초기 스키마 정의
- [✓] `ddl-auto`를 `validate`로 전환
- [✓] HTTP 세션은 별도 테이블 없이 메모리 세션으로 유지
- [✓] Flyway 실제 실행 및 스키마 검증

### 3. 서버 실행 및 검증

- [✓] 서버 컴파일 검증
- [✓] PostgreSQL 연결 상태 확인
- [✓] 뉴스 조회·세션·키워드 API 검증
- [✓] Defender 프로젝트 경로 예외 등록 확인
- [✓] Flyway 적용 후 컴파일 검증 (JDK 17 및 관리자 권한 환경)
- [✓] Flyway 적용 후 서버 실행 및 Migration 검증 (H2 프로필)
- [✓] Migration 적용 후 세션·뉴스 API 응답 검증
- [✓] PostgreSQL Docker 컨테이너 실행 확인
- [✓] PostgreSQL 프로필 서버 기동 및 DB 연결 검증
- [✓] 기존 PostgreSQL 스키마 Flyway baseline 버전 1 편입 확인
- [✓] PostgreSQL 세션·뉴스 API 응답 검증
- [✓] 비어 있는 PostgreSQL DB에서 V1 Migration 신규 적용 검증
- [✓] 신규 Migration DB의 테이블·이력·API 검증 후 임시 DB 정리

### 4. 핵심 기능 확장

- [-] AI 번역·요약 및 결과 캐시 (사용자 요청으로 일단 보류)
- [ ] 세션 만료·재발급 정책 정리

### 5. 앱 연동

- [✓] Android 연동용 API 계약 초안 및 페이지 응답 구조 정리
- [✓] Android Room 캐시·세션 쿠키 동기화 방식 정의

## 관리 원칙

- Android 프로젝트는 서버 작업에서 수정하지 않는다.
- 큰 기능 추가나 구조 변경이 있을 때 이 문서를 갱신한다.
- 세부 이슈는 장문으로 기록하지 않고 작업 결과에 간단히 반영한다.
- 사용자가 서버 종료를 요청하면 Spring Boot 서버와 Docker Compose 컨테이너를 함께 종료한다.
- 사용자가 GitHub 배포를 요청하면 진행 내용을 정리한 Commit Message를 작성하고 `develop` 브랜치에서 Commit 및 Push한다.
