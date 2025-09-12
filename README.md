# AI 통합 서비스 시스템

뉴스 크롤링, 퀴즈 생성, 콘텐츠 필터링 등 3개의 AI 서비스를 통합한 FastAPI 기반 시스템입니다.

## 프로젝트 구조 (모듈식 모놀리스)

```
app/
├── main.py                      # FastAPI 메인 애플리케이션 (3개 모듈 통합)
├── core/                        # 공통 설정
│   ├── config.py               # 환경변수/설정(.env 로딩)
│   ├── database.py             # 데이터베이스 연결 관리
│   └── logging.py              # 로깅 설정
├── modules/                     # 각 AI 서비스 모듈
│   ├── news_crawler/           # 뉴스 크롤링 모듈
│   │   ├── __init__.py
│   │   ├── router.py           # /api/v1/news/* 엔드포인트
│   │   ├── service.py          # RSS 수집, 콘텐츠 추출, TextRank 요약 비즈니스 로직
│   │   ├── models.py           # 뉴스 관련 데이터베이스 모델
│   │   ├── schemas.py          # 뉴스 관련 API 스키마
│   │   ├── interfaces.py       # 서비스 인터페이스 정의 (Protocol)
│   │   └── validators.py       # 요청 데이터 검증 로직
│   ├── quiz_generator/         # 퀴즈 생성 AI 모듈
│   │   ├── __init__.py
│   │   ├── router.py           # /api/v1/quiz/* 엔드포인트
│   │   ├── service.py          # AI 퀴즈 생성, 답안 검증 비즈니스 로직
│   │   ├── models.py           # 퀴즈 관련 데이터베이스 모델
│   │   └── schemas.py          # 퀴즈 관련 API 스키마
│   └── content_filter/         # 콘텐츠 필터링 AI 모듈
│       ├── __init__.py
│       ├── router.py           # /api/v1/filter/* 엔드포인트
│       ├── service.py          # AI 비속어 탐지, 콘텐츠 정화 비즈니스 로직
│       ├── models.py           # 필터링 관련 데이터베이스 모델
│       └── schemas.py          # 필터링 관련 API 스키마
├── shared/                     # 공통 유틸리티
│   ├── __init__.py
│   ├── utils/                  # 공통 함수들
│   │   ├── __init__.py
│   │   ├── time.py            # KST/UTC 변환, 시간 처리
│   │   └── types.py           # 공통 타입 힌트/데이터클래스
│   ├── middleware/            # 공통 미들웨어
│   │   └── __init__.py
│   └── exceptions/            # 예외 처리
│       └── __init__.py
└─tests/
    ├─test_news_crawler/       # 뉴스 크롤링 모듈 테스트
    │   ├─__init__.py
    │   ├─test_service.py      # 비즈니스 로직 테스트
    │   └─test_router.py       # API 엔드포인트 테스트
    ├─test_quiz_generator/     # 퀴즈 생성 모듈 테스트
    │   ├─__init__.py
    │   └─test_service.py      # AI 퀴즈 생성 테스트
    └─test_content_filter/     # 콘텐츠 필터링 모듈 테스트
        ├─__init__.py
        └─test_service.py      # AI 필터링 테스트
```

## 주요 기능

### 1. 뉴스 크롤링 AI 서비스 (`/api/v1/news/`)
- **RSS 피드 수집**: 서울경제신문의 증권, 부동산, 경제 섹션 자동 수집
- **콘텐츠 추출**: Trafilatura를 활용한 정확한 뉴스 본문 추출
- **지능적 요약**: TextRank 알고리즘 기반 핵심 문장 추출 (백업: 단순 요약)
- **독립 요약 API**: 임의 텍스트에 대한 TextRank/Simple 요약 제공
- **성공률 모니터링**: TextRank 요약 성공률 실시간 추적
- **자동 스케줄링**: 정해진 시간에 자동 실행
- **수동 실행**: API를 통한 즉시 크롤링 실행

### 2. 퀴즈 생성 AI 서비스 (`/api/v1/quiz/`)
- **AI 퀴즈 생성**: 뉴스 기사를 기반으로 퀴즈 자동 생성
- **다양한 문제 유형**: 객관식, 주관식, OX 퀴즈 등 지원
- **난이도 조절**: 사용자 레벨에 맞는 난이도 설정
- **정답 검증**: AI를 활용한 답안 자동 채점
- **학습 분석**: 사용자 응답 패턴 분석 및 피드백

### 3. 콘텐츠 필터링 AI 서비스 (`/api/v1/filter/`)
- **비속어 탐지**: AI 모델을 사용한 한국어 비속어 자동 탐지
- **부적절한 콘텐츠 분류**: 폭력, 선정성, 혐오 표현 등 분류
- **실시간 필터링**: API를 통한 실시간 콘텐츠 검사
- **커스텀 규칙**: 도메인별 맞춤 필터링 규칙 설정

### 4. 통합 시스템 관리
- **모듈식 아키텍처**: 각 AI 서비스의 독립적 개발 및 배포
- **공통 기능 공유**: 데이터베이스, 로깅, 인증 등 공통 기능 중앙화
- **확장 가능성**: 새로운 AI 서비스 모듈 쉽게 추가 가능
- **통합 모니터링**: 전체 시스템 상태 및 각 모듈별 헬스체크

## 환경 설정

### 필수 환경변수
프로젝트 루트에 `.env` 파일을 생성하고 다음 설정을 추가하세요:

```env
# 데이터베이스 연결 정보
MYSQL_DSN=mysql+pymysql://username:password@host:3306/database?charset=utf8mb4

# 스케줄링 설정 (예: 매일 오전 9시)
SCHEDULE_HOUR=9
SCHEDULE_MINUTE=0

# AI 모델 설정
OPENAI_API_KEY=your_openai_api_key
HUGGINGFACE_API_KEY=your_huggingface_api_key
```

### RSS 피드 소스 (뉴스 크롤링 모듈)
현재 다음 RSS 피드를 수집합니다:
- 증권: https://www.sedaily.com/rss/finance
- 부동산: https://www.sedaily.com/rss/realestate  
- 경제: https://www.sedaily.com/rss/economy

## 실행 방법

### 개발 환경
```bash
# 의존성 설치
pip install -r requirements.txt

# 환경변수 설정 후 실행
python app/main.py

# TextRank 요약 기능 테스트
curl -X POST "http://localhost:8000/api/v1/news/summarize" \
  -H "Content-Type: application/json" \
  -d '{"text": "긴 텍스트를 여기에 입력하세요...", "method": "textrank"}'
```


## API 엔드포인트

### 전체 시스템
- `GET /` - 시스템 정보 및 서비스 목록
- `GET /health` - 전체 시스템 헬스체크

### 뉴스 크롤링 서비스
- `GET /api/v1/news/health` - 뉴스 서비스 헬스체크
- `POST /api/v1/news/crawl` - 수동 크롤링 실행 및 DB 저장 (TextRank 성공률 포함)
- `GET /api/v1/news/articles` - 수집된 기사 조회
- `GET /api/v1/news/articles/{article_id}` - 특정 기사 상세 조회
- `POST /api/v1/news/summarize` - 텍스트 요약 API (TextRank/Simple 선택 가능)

### 퀴즈 생성 서비스
- `GET /api/v1/quiz/health` - 퀴즈 서비스 헬스체크
- `POST /api/v1/quiz/generate` - 퀴즈 생성 요청 및 DB 저장
- `GET /api/v1/quiz/{quiz_id}` - 퀴즈 조회

### 콘텐츠 필터링 서비스
- `GET /api/v1/filter/health` - 필터링 서비스 헬스체크
- `POST /api/v1/filter/check` - 콘텐츠 검사
- `GET /api/v1/filter/rules` - 필터링 규칙 조회

## 로그 모니터링

시스템 로그는 다음 형식으로 출력됩니다:
```
[2024-01-15 14:30:25,123] INFO: AI 통합 서비스 시작
[2024-01-15 14:30:26,456] INFO: [news_crawler] RSS 피드 수집 시작
[2024-01-15 14:30:27,789] INFO: [quiz_generator] 퀴즈 생성 완료: quiz_id=12345
[2024-01-15 14:30:28,012] WARNING: [content_filter] 의심스러운 콘텐츠 탐지
[2024-01-15 14:30:29,345] ERROR: [news_crawler] 데이터베이스 연결 실패
```

서버 환경에서는 MobaXterm 등을 통해 실시간 로그를 모니터링할 수 있습니다.

## 개발 가이드

### 모듈별 개발 방식

각 모듈은 독립적으로 개발할 수 있습니다:

1. **새로운 모듈 추가**:
   ```bash
   mkdir app/modules/new_service
   touch app/modules/new_service/{__init__.py,router.py,service.py,models.py,schemas.py}
   ```

2. **라우터 등록**: `app/main.py`에서 새 모듈의 라우터 추가
   ```python
   from app.modules.new_service.router import router as new_router
   app.include_router(new_router, prefix="/api/v1/new", tags=["새 서비스"])
   ```

3. **테스트 추가**: `tests/test_new_service/` 폴더에 테스트 코드 작성

### 공통 기능 활용

- **데이터베이스**: `app/core/database.py`에서 공통 DB 연결 관리
- **로깅**: `app/core/logging.py`에서 통일된 로그 형식 사용
- **유틸리티**: `app/shared/utils/`의 공통 함수들 활용
- **예외처리**: `app/shared/exceptions/`의 커스텀 예외 사용

### 확장 가능성

- **새로운 AI 서비스**: `app/modules/` 아래에 새 모듈 추가
- **마이크로서비스 전환**: 각 모듈을 독립적인 서비스로 분리 가능
- **다른 데이터 소스**: 뉴스 크롤링 외 다른 데이터 소스 추가 가능
- **다양한 AI 모델**: 각 서비스에서 다른 AI 모델 사용 가능

## 배포 및 운영

### 단계별 배포 전략
1. **개발**: 로컬 환경에서 각 모듈 개별 개발
2. **테스트**: 통합 환경에서 모든 모듈 연동 테스트
3. **스테이징**: 운영과 동일한 환경에서 최종 검증
4. **운영**: 컨테이너 기반 배포 및 모니터링

### 모니터링 및 알림
- **시스템 메트릭**: CPU, 메모리, 디스크 사용량 모니터링
- **애플리케이션 로그**: 각 모듈별 성능 및 에러 추적
- **API 응답 시간**: 각 엔드포인트별 응답 시간 측정
- **알림 설정**: 임계치 초과 시 자동 알림 발송