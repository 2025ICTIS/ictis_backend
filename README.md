# 충남 탐험가 (Chungnam Explorer) Backend

충청남도의 숨은 맛집·로컬 상권을 탐험하고 방문 스탬프, 리뷰, 랭킹, AI 맞춤 추천을 제공하는 모바일 웹앱 **「충남 탐험가」**의 REST API 백엔드입니다.

---

## 기술 스택
- **Framework**: Spring Boot 3.3.5 (Java 17)
- **Database**: MySQL 8 (테스트 환경: H2 MySQL 모드)
- **ORM**: Spring Data JPA / Hibernate
- **Security & Auth**: Spring Security + JWT (`Authorization: Bearer <token>`, JJWT 0.12.6)
- **API Docs**: SpringDoc OpenAPI 3 / Swagger UI (`springdoc-openapi-starter-webmvc-ui`)
- **Build**: Gradle

---

## API 명세 요약 (프론트엔드 계약 기준)

| 구분 | Method | Path | 인증 | 상태코드 | 설명 |
|---|---|---|---|---|---|
| 회원가입 | `POST` | `/user/create` | 불필요 | `201 Created` | 아이디 중복 불가(`409`), 비밀번호 4자리 이상 BCrypt 암호화 |
| 로그인 | `POST` | `/login` | 불필요 | `200 OK` | `{ "token": "<JWT>" }` 반환 |
| 내 정보 조회 | `GET` | `/user/show/information` | 필수 | `200 OK` | `name`, `nickname`, `consumerType`, `stamps`, `reviews` |
| 내 리뷰 조회 | `GET` | `/user/show/myReview` | 필수 | `200 OK` | `{ "board": [{ "id", "postedTime", "content" }] }` |
| 사용자 랭킹 | `GET` | `/user/show/ranking` | 선택 | `200 OK` | `{ "users": [{ "nickname", "amountOfFirst", "amountOfReview" }] }` |
| AI 추천 | `POST` | `/gpt/chat` | 선택 | `200 OK` | 배열 반환 (`longtitude` 키 유지). OpenAI 키 미설정 시 DB/Mock Fallback |
| 매장 검색 | `GET` | `/store/list?addressPart={검색어}` | 선택 | `200 OK` | `{ "storeList": [...] }` (`longtitude`, `firstUserId`, `board`, `favorite`) |
| 리뷰 작성 *(확장)* | `POST` | `/store/{storeId}/review` | 필수 | `201 Created` | 특정 매장에 리뷰 등록 |
| 스탬프 적립 *(확장)* | `POST` | `/store/{storeId}/visit` | 필수 | `201 Created` | 방문 스탬프 적립 및 최초 방문자(`firstUserId`) 자동 등록 |

> **프론트엔드 계약 주의사항**
> - `/gpt/chat`과 `/store/list`의 경도(longitude) JSON 키 이름은 프론트엔드 계약에 맞춰 **`longtitude`**로 직렬화됩니다.
> - CORS는 `http://localhost:5173` 및 `.env`의 `CORS_ALLOWED_ORIGINS`를 허용하며 `Authorization` 헤더를 Expose 합니다.

---

## 환경 변수 설정 (`.env`)

프로젝트 루트에 `.env.example`을 복사해 `.env` 파일을 생성하세요. (`application.yml`에서 `optional:file:.env[.properties]`로 자동 로드됩니다.)

```bash
cp .env.example .env
```

```properties
# Database (MySQL 8)
DB_URL=jdbc:mysql://localhost:3306/chungnam_explorer?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Seoul&characterEncoding=UTF-8
DB_USERNAME=root
DB_PASSWORD=root
JPA_DDL_AUTO=update

# Server
SERVER_PORT=8080

# JWT (32바이트 이상 권장)
JWT_SECRET=Y2h1bmduYW0tZXhwbG9yZXItc3VwZXItc2VjcmV0LWtleS1mb3Itand0LWhzMjU2LTIwMjU=
JWT_EXPIRATION_MS=86400000

# CORS (프론트엔드 개발/배포 도메인 콤마 구분)
CORS_ALLOWED_ORIGINS=http://localhost:5173,https://your-production-domain.com

# OpenAI API (비워두면 DB 기반 추천 + Mock Fallback으로 동작)
OPENAI_API_KEY=
OPENAI_BASE_URL=https://api.openai.com/v1
OPENAI_MODEL=gpt-4o-mini

# 초기 시드 데이터 자동 적재
SEED_ENABLED=true
```

---

## 로컬 실행 방법

### 1. MySQL 8 실행
Docker Compose로 간편하게 MySQL 8을 띄울 수 있습니다:
```bash
docker compose up -d
```
또는 로컬 MySQL 8에 `chungnam_explorer` 데이터베이스를 생성하세요:
```sql
CREATE DATABASE chungnam_explorer CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 서버 실행 (Java 17 & Gradle 필요)
```bash
gradle bootRun
```
IntelliJ IDEA에서는 `ChungnamExplorerApplication`을 바로 실행할 수 있습니다.

### 3. 테스트 실행 (H2 인메모리 DB로 독립 실행)
```bash
gradle test
```

---

## Swagger (OpenAPI) 문서
서버 기동 후 아래 주소에서 모든 API를 확인하고 테스트할 수 있습니다.
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

> 인증이 필요한 API 테스트 방법: `POST /login`으로 발급받은 `token`을 Swagger UI 우측 상단 **Authorize** 버튼에 입력하면 `Authorization: Bearer <token>` 헤더가 자동 포함됩니다.

---

## 초기 시드 데이터
`SEED_ENABLED=true` 상태에서 DB가 비어 있으면 서버 기동 시 자동으로 적재됩니다:
- **샘플 계정** (비밀번호 공통: `1234`):
  - `explorer1` (`탐험가A`)
  - `explorer2` (`천안미식가`)
  - `explorer3` (`백제여행자`)
  - `explorer4` (`서해바다러버`)
- **충남 주요 시·군 샘플 매장 12곳**: 천안(동남구/서북구), 공주, 보령, 아산, 서산, 부여의 실제 좌표 기반 로컬 맛집 및 카페 + 초기 리뷰/스탬프 데이터
