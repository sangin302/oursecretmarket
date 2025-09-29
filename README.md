## OSM 통합 프로젝트 (AI · BE · FE)

금융/경제 학습 서비스. AI(뉴스 크롤링·요약, 퀴즈 생성, 콘텐츠 필터링), BE(Spring Boot), FE(React+Vite)로 구성된 모노레포입니다.

## 목차
- 소개와 아키텍처 개요
- 폴더 구조
- 로컬 개발 빠른 시작
- 환경변수/시크릿
- 프론트엔드(FE)
- 백엔드(BE)
- AI 서비스(AI)
- 주요 서비스
---

### 소개와 아키텍처 개요

- 청소년 경제 교육 플랫폼, 우리들의 비밀장터 (Our Secret Market, OSM)
- 팀원
    최상인 : 팀장, BE, AI
    함영은 : BE, AI
    김건학 : BE 팀장, INFRA
    이석규 : INFRA 팀장, BE
    송명철 : FE 팀장
    신정운 : FE

데이터 플로우(텍스트 다이어그램):
```
사용자 브라우저(FE)
   ↓
BE(Spring Boot, /api/*) ──> DB(MySQL/H2 dev), Redis
   │
   └──(WebClient, REST)──> AI(FastAPI, /api/v1/*) ──> 외부 AI/GMS, 뉴스 RSS
```

---

### 최상위 폴더 구조
```
S13P21A306/
├─ FE/                # 프론트엔드(React+Vite)
├─ BE/                # 백엔드(Spring Boot)
├─ AI/                # AI(FastAPI)
├─ exec/              # 배포/운영 문서 및 DB 덤프
└─ README.md          # 본 문서
```

---

### 로컬 빠른 시작

1) FE
```
cd FE
npm ci
npm run dev
```
기본 개발 서버: http://localhost:5173

2) BE
```
cd BE
./gradlew bootRun
```
기본 포트: 8080, 헬스체크: `GET /health-check`, 루트: `GET /`

3) AI
```
cd AI
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```
헬스체크: `GET /health`, 루트: `GET /`

---

### 환경변수/시크릿

- FE (`.env` 예시)
```
VITE_BACK_URL=http://localhost:8080
VITE_S3_REGION=ap-northeast-2
VITE_S3_ACCESS_KEY_ID=...
VITE_S3_SECRET_ACCESS_KEY=...
VITE_S3_BUCKET_NAME=...
```

- BE (`application.yml` · 프로필별 오버레이)
```
SPRING_PROFILES_ACTIVE=dev|prod
SERVER_PORT=8080
JWT_SECRET=변경필수
LLM_API_KEY=옵션

# prod 프로필에서 사용
DB_HOST=localhost
DB_PORT=3306
DB_NAME=fintech-osm
DB_USERNAME=ssafy
DB_PASSWORD=ssafy

# OAuth2 리다이렉트
OAUTH2_KAKAO_REDIRECT_URI_DEV=...
OAUTH2_KAKAO_ERROR_REDIRECT_URI_DEV=...
OAUTH2_KAKAO_REDIRECT_URI_PROD=...
OAUTH2_KAKAO_ERROR_REDIRECT_URI_PROD=...
```

- AI (`.env` 예시)
```
DB_USERNAME=...
DB_PASSWORD=...
DB_HOST=localhost
DB_PORT=3306
DB_NAME=...
GMS_KEY=...
OPENAI_MODEL=gpt-5-mini
OPENAI_MAX_TOKENS=1000
OPENAI_TEMPERATURE=0.3
SCHED_HOUR=3
SCHED_MINUTE=0
RUN_CRAWL_ON_STARTUP=false
TEST_CRAWL_1MIN=false
```

---

## 프론트엔드(FE)

기술 스택
- React 19, TypeScript 5.8, Vite 7
- 상태: Zustand
- 라우팅: React Router 7
- UI: Tailwind, Flowbite, framer-motion
- 통신: Axios 래퍼(`src/shared/api/api.ts`)와 401 자동 재발급
- 스토리지: AWS S3 업로드 유틸(`src/shared/utils/s3.ts`)

개발 서버/프록시
- `vite.config.ts`에서 `/api` → `https://api.fintech-osm.store` 프록시(로컬 개발 시 `.env`의 `VITE_BACK_URL`로 직접 호출도 가능)

주요 스크립트
```
npm run dev          # format → lint:fix → typecheck → vite
npm run build        # 빌드
npm run preview      # 로컬 프리뷰
```

폴더 구조 요약
```
FE/src/
├─ features/      # 도메인별 기능(auth, news, products, quiz 등)
├─ pages/         # 라우팅 페이지
├─ components/    # atoms/blocks/layout 공용 컴포넌트
├─ shared/        # api, utils, 공용 도구
└─ routes/        # 라우팅 설정
```

런타임 구성
- API 기본 URL: `VITE_BACK_URL`
- 인증: Access Token 로컬스토리지, 401 시 `/api/auth/token`으로 재발급
- 업로드: `VITE_S3_*` 값 필요, CORS 설정 필요

---

## 백엔드(BE)

기술 스택
- Spring Boot 3.5, Java 21, Gradle
- Web/WebFlux, Security, OAuth2 Client, JPA, Redis, Actuator, Prometheus, springdoc-openapi

런타임
- 프로필: `dev`(H2 인메모리) / `prod`(MySQL)
- 루트: `GET /` 환영 메시지, `GET /health-check` 헬스체크
- Swagger UI: `/swagger-ui/index.html` (springdoc 기본)
- Prometheus: `/actuator/prometheus` (노출 설정 필요)

AI 연동
- WebClient/RestTemplate를 통해 AI FastAPI 호출

데이터베이스
- dev: H2 메모리, `ddl-auto: create`
- prod: MySQL, `ddl-auto: validate`

빌드/실행
```
./gradlew bootRun
./gradlew build
java -jar build/libs/*.jar
```

---

## AI 서비스(AI)

기능 모듈
- 뉴스 크롤링: RSS 수집 → 본문 추출(Trafilatura) → 요약(OpenAI GPT, TextRank 폴백) → DB 저장, 모니터링 API
- 퀴즈 생성: 뉴스 기반 객관식/주관식 생성, 스케줄러/파인튜닝 훅
- 콘텐츠 필터링: 한국어 비속어 탐지/분류, 실시간 검사, 커스텀 규칙

주요 엔드포인트
- 루트/헬스: `GET /`, `GET /health`
- 뉴스: `/api/v1/news/*`
- 모니터링: `/api/v1/news/monitoring/*`
- 퀴즈: `/api/v1/quiz/*`
- 필터: `/api/v1/filter/*`

스케줄링
- APScheduler, KST 기준 `SCHED_HOUR`/`SCHED_MINUTE` 크론 잡
- `RUN_CRAWL_ON_STARTUP`, `TEST_CRAWL_1MIN` 옵션 지원

실행
```
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

테스트
```
python -m pytest tests -v
```

---

## 도커/인프라/배포 파이프라인

- 각 모듈별 `Dockerfile` 존재, `infra/dev/docker/*.yaml`, Nginx 설정 제공.
- Jenkins 폴더에 Blue-Green 배포, 빌드 스크립트 존재(프론트/백/AI 각각).
- BE Actuator + Micrometer Prometheus 연동. AI/BE 모니터링용 `infra/dev/monitoring/docker-compose.yml` 제공.

---



## 서비스 소개

1. 퀴즈 생성 AI
![image__11_](/uploads/0b4605a59ad7fee50d03ed2b7a5ebc33/image__11_.png)
- DB에 쌓여있는 뉴스를 기반으로 매일 10문제 생성
- 퀴즈를 통해 하루 최대 80,000쌀 획득 가능

2. 장터 서비스
![image__12_](/uploads/339e24fcdba5ed47b1dbbdd955a0fc77/image__12_.png)
- 교내 기반으로만 진행되는 마켓 거래 서비스
- 희망가 제시를 통한 수요 공급의 흐름 학습 가능

3. 마니또 서비스 
![image__13_](/uploads/e6d79108036b9b29f9f14e5b0971237e/image__13_.png)
- 장터와 동일하게 진행
- 장터와 다르게, 기간을 설정하여 해당 기간 내 여러번 거래가 가능

4. 뉴스 모아보기
![image__15_](/uploads/f4f45177e6814176c52430294d25507b/image__15_.png)
- 매일 6~9개의 뉴스를 '서울경제 RSS' 기반으로 크롤링
- 특정 카테고리 및 기간별 뉴스 모아보기 가능

5. 대시보드 페이지
![image__16_](/uploads/95f120011aa1398f83a03b404a05cf89/image__16_.png)
- 내가 활동한 모든 서비스를 모아서 볼 수 있는 대시보드
- 내가 낸 세금, 학교 순위, 학교 총 순위, 내가 쓴 글, 성사된 거래, 전체 학습일 등을 볼 수 있음

6. 세금 징수
![image__17_](/uploads/f645107910a6277c152bc35476b63494/image__17_.png)
- 문제를 풀면, 일정 소득의 비율에 따라 과세 기준을 제시하고,
- 세금을 내고 난 뒤의 '쌀'이 저장이 된다

7. 상단 광고 서비스
![image__14_](/uploads/3f243274e7d4b1330263f7d0a2e8e9b8/image__14_.png)
- 장터/마니또 페이지에서 내 글이 상단에 노출이 되도록 설정 가능
- light, basic, premium 3가지 단계가 있음
- 노출 가중치가 점점 높아지며, 가격이 비싸짐짐