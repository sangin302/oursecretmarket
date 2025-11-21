# OSM(우리들의 학교 주식 시장) 포팅 매뉴얼

## 목차

1. [프로젝트 개요](#1-프로젝트-개요)
2. [개발 환경 요구사항](#2-개발-환경-요구사항)
3. [소스코드 클론 및 프로젝트 구조](#3-소스코드-클론-및-프로젝트-구조)
4. [백엔드 설정 및 실행](#4-백엔드-설정-및-실행)
5. [프론트엔드 설정 및 실행](#5-프론트엔드-설정-및-실행)
6. [데이터베이스 설정](#6-데이터베이스-설정)
7. [외부 서비스 설정](#7-외부-서비스-설정)
8. [Docker 배포](#8-docker-배포)
9. [시연 시나리오](#9-시연-시나리오)
10. [트러블슈팅](#10-트러블슈팅)

---

## 1. 프로젝트 개요

**OSM(우리들의 학교 주식 시장)**은 학생들이 가상 주식 거래를 통해 금융 교육을 받을 수 있는 플랫폼입니다.

### 기술 스택

#### 백엔드
- **Java 21**
- **Spring Boot 3.5.5**
- **Spring Security + OAuth2** (카카오 로그인)
- **JWT** (인증 토큰)
- **JPA/Hibernate** (ORM)
- **MySQL 8** (운영 DB)
- **H2 Database** (개발 DB)
- **Redis** (캐시 및 세션)
- **Gradle 8.14.3** (빌드 도구)

#### 프론트엔드
- **Node.js 18+**
- **React 19.1.1**
- **TypeScript 5.8.3**
- **Vite 7.1.2** (빌드 도구)
- **Tailwind CSS** (스타일링)
- **Zustand** (상태 관리)
- **Axios** (HTTP 클라이언트)

#### DevOps
- **Docker** (컨테이너화)
- **Docker Compose** (오케스트레이션)
- **Nginx** (웹 서버)
- **Jenkins** (CI/CD)

---

## 2. 개발 환경 요구사항

### 필수 소프트웨어

#### 백엔드 개발
```bash
# Java 21 설치
sudo apt update
sudo apt install openjdk-21-jdk

# 버전 확인
java --version
# 출력: openjdk 21.x.x

# Gradle 설치 (프로젝트에 wrapper 포함)
# 별도 설치 불필요
```

#### 프론트엔드 개발
```bash
# Node.js 18+ 설치 (NVM 사용 권장)
curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.39.0/install.sh | bash
source ~/.bashrc
nvm install 18
nvm use 18

# 버전 확인
node --version  # v18.x.x
npm --version   # 9.x.x
```

#### 데이터베이스
```bash
# MySQL 8 설치
sudo apt install mysql-server-8.0

# Redis 설치
sudo apt install redis-server

# 서비스 시작
sudo systemctl start mysql
sudo systemctl start redis-server
```

#### Docker (선택사항)
```bash
# Docker 설치
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Docker Compose 설치
sudo apt install docker-compose

# 버전 확인
docker --version
docker-compose --version
```

---

## 3. 소스코드 클론 및 프로젝트 구조

### Git 클론
```bash
# 프로젝트 클론
git clone https://lab.ssafy.com/s13-webmobile1-sub2/S13P21A306.git
cd S13P21A306
```

### 프로젝트 구조
```
S13P21A306/
├── BE/                     # 백엔드
│   └── S13P21A306/
│       ├── src/            # 소스 코드
│       ├── build.gradle    # Gradle 설정
│       ├── Dockerfile      # Docker 이미지
│       └── infra/          # 인프라 설정
├── FE/                     # 프론트엔드
│   └── S13P21A306/
│       ├── src/            # React 소스
│       ├── package.json    # 의존성
│       ├── vite.config.ts  # Vite 설정
│       └── Dockerfile      # Docker 이미지
└── AI/                     # AI 서비스 (FastAPI)
```

---

## 4. 백엔드 설정 및 실행

### 4.1 환경 변수 설정

`BE/S13P21A306/` 디렉토리에 `.env` 파일 생성:

```bash
cd BE/S13P21A306
vi .env
```

`.env` 파일 내용:
```env
# 기본 설정
SPRING_PROFILES_ACTIVE=dev
SERVER_PORT=8080

# JWT 설정 (필수)
JWT_SECRET=your-secret-key-min-256-bits-long-for-hs256-algorithm

# 데이터베이스 설정 (prod 프로필 사용 시)
DB_HOST=localhost
DB_PORT=3306
DB_NAME=fintech_osm
DB_USERNAME=ssafy
DB_PASSWORD=ssafy

# OAuth2 카카오 설정
OAUTH2_KAKAO_CLIENT_ID=ea59fdcccd95d3c818cf6229092fa16e
OAUTH2_KAKAO_CLIENT_SECRET=HhnmD2uhSLhfPqghwTm9zRcUiIPF82YV
OAUTH2_KAKAO_AUTHORIZATION_URI=https://kauth.kakao.com/oauth/authorize
OAUTH2_KAKAO_TOKEN_URI=https://kauth.kakao.com/oauth/token
OAUTH2_KAKAO_USER_INFO_URI=https://kapi.kakao.com/v2/user/me

# Redirect URI (dev)
OAUTH2_KAKAO_REDIRECT_URI_DEV=http://localhost:3000/oauth/redirect
OAUTH2_KAKAO_ERROR_REDIRECT_URI_DEV=http://localhost:3000/login

# Redirect URI (prod)
OAUTH2_KAKAO_REDIRECT_URI_PROD=https://fintech-osm.store/oauth/redirect
OAUTH2_KAKAO_ERROR_REDIRECT_URI_PROD=https://fintech-osm.store/login

# LLM API (선택사항)
LLM_API_KEY=your-llm-api-key
```

### 4.2 데이터베이스 초기화 (운영 환경)

MySQL 데이터베이스 생성:
```sql
# MySQL 접속
mysql -u root -p

# 데이터베이스 및 사용자 생성
CREATE DATABASE fintech_osm CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'ssafy'@'localhost' IDENTIFIED BY 'ssafy';
GRANT ALL PRIVILEGES ON fintech_osm.* TO 'ssafy'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### 4.3 백엔드 빌드 및 실행

#### 개발 환경 (H2 인메모리 DB 사용)
```bash
cd BE/S13P21A306

# Gradle 빌드
./gradlew clean build

# 개발 모드 실행 (H2 DB 자동 생성)
./gradlew bootRun --args='--spring.profiles.active=dev'

# 또는 JAR 파일로 실행
java -jar -Dspring.profiles.active=dev build/libs/osm-0.0.1-SNAPSHOT.jar
```

#### 운영 환경 (MySQL 사용)
```bash
# 운영 모드 실행
./gradlew bootRun --args='--spring.profiles.active=prod'

# 또는
java -jar -Dspring.profiles.active=prod build/libs/osm-0.0.1-SNAPSHOT.jar
```

### 4.4 백엔드 확인
```bash
# API 헬스체크
curl http://localhost:8080/health-check

# H2 콘솔 접속 (개발 모드만)
# 브라우저: http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:devdb
# Username: sa
# Password: (비어있음)

# Swagger API 문서
# 브라우저: http://localhost:8080/swagger-ui/index.html
```

---

## 5. 프론트엔드 설정 및 실행

### 5.1 환경 변수 설정

`FE/S13P21A306/` 디렉토리에 `.env` 파일 생성:

```bash
cd FE/S13P21A306
vi .env
```

`.env` 파일 내용:
```env
# 백엔드 API URL
VITE_BACK_URL=http://localhost:8080

# AWS S3 설정 (프로필 이미지 업로드)
VITE_S3_BUCKET_NAME=fintech-osm-files
VITE_S3_REGION=ap-northeast-2
VITE_S3_ACCESS_KEY_ID=your-access-key
VITE_S3_SECRET_ACCESS_KEY=your-secret-key

# 카카오 OAuth
VITE_KAKAO_CLIENT_ID=ea59fdcccd95d3c818cf6229092fa16e
VITE_KAKAO_CLIENT_SECRET=HhnmD2uhSLhfPqghwTm9zRcUiIPF82YV
VITE_KAKAO_AUTHORIZATION_URI=https://kauth.kakao.com/oauth/authorize
VITE_KAKAO_TOKEN_URI=https://kauth.kakao.com/oauth/token
VITE_KAKAO_USER_INFO_URI=https://kapi.kakao.com/v2/user/me
VITE_KAKAO_REDIRECT_URI=http://localhost:8080/api/auth/sign-in/kakao
```

### 5.2 의존성 설치 및 실행

```bash
cd FE/S13P21A306

# 의존성 설치
npm install

# 개발 서버 실행
npm run dev

# 빌드 (운영 배포용)
npm run build

# 빌드 결과물 미리보기
npm run preview
```

### 5.3 프론트엔드 확인
```bash
# 개발 서버 접속
# 브라우저: http://localhost:5173

# 빌드 확인
ls -la dist/
```

---

## 6. 데이터베이스 설정

### 6.1 개발 환경 (H2)
- 자동 설정: Spring Boot가 자동으로 인메모리 DB 생성
- DDL: `spring.jpa.hibernate.ddl-auto=create`로 테이블 자동 생성
- 초기 데이터: `DataInitializerConfig` 클래스가 자동 실행

### 6.2 운영 환경 (MySQL)

#### 스키마 생성 (JPA 자동 생성 또는 수동)
```sql
-- JPA가 자동 생성하지 않을 경우 수동으로 실행
-- 엔티티 클래스 기반으로 테이블 구조 생성 필요

-- 예시: User 테이블
CREATE TABLE users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255),
    nickname VARCHAR(100),
    profile_image VARCHAR(500),
    provider VARCHAR(50),
    school_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (school_id) REFERENCES schools(school_id)
);

-- 나머지 테이블들도 엔티티 클래스 참고하여 생성
```

### 6.3 Redis 설정

```bash
# Redis 서버 시작
redis-server

# Redis CLI로 접속 테스트
redis-cli ping
# 응답: PONG
```

---

## 7. 외부 서비스 설정

### 7.1 카카오 OAuth2 설정

1. [Kakao Developers](https://developers.kakao.com) 접속
2. 애플리케이션 생성 또는 기존 앱 사용
3. 앱 설정:
   - **앱 키**: REST API 키 복사 → `OAUTH2_KAKAO_CLIENT_ID`
   - **보안**: Client Secret 생성 → `OAUTH2_KAKAO_CLIENT_SECRET`
   - **플랫폼**: Web 플랫폼 등록
     - 사이트 도메인: `http://localhost:3000` (개발)
     - 사이트 도메인: `https://fintech-osm.store` (운영)
   - **Redirect URI** 등록:
     - `http://localhost:8080/api/auth/sign-in/kakao` (개발)
     - `https://api.fintech-osm.store/api/auth/sign-in/kakao` (운영)

### 7.2 AWS S3 설정 (프로필 이미지)

1. AWS Console에서 S3 버킷 생성: `fintech-osm-files`
2. 버킷 정책 설정 (CORS):
```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "PublicReadGetObject",
            "Effect": "Allow",
            "Principal": "*",
            "Action": "s3:GetObject",
            "Resource": "arn:aws:s3:::fintech-osm-files/*"
        }
    ]
}
```
3. IAM 사용자 생성 및 액세스 키 발급
4. 환경 변수에 설정

### 7.3 AI 서비스 (FastAPI)

```bash
cd AI
# Python 환경 설정 및 FastAPI 실행
# (AI 서비스 별도 문서 참고)
```

---

## 8. Docker 배포

### 8.1 Docker 이미지 빌드

#### 백엔드 이미지
```bash
cd BE/S13P21A306

# JAR 파일 빌드
./gradlew clean build

# Docker 이미지 빌드
docker build -t fintech-osm-backend:latest .
```

#### 프론트엔드 이미지
```bash
cd FE/S13P21A306

# 프론트엔드 빌드
npm run build

# Docker 이미지 빌드
docker build -t fintech-osm-frontend:latest .
```

### 8.2 Docker Compose 실행

#### Blue-Green 배포 (백엔드)
```bash
cd BE/S13P21A306/infra/dev/docker

# Blue 환경 실행
docker-compose -f docker-compose-blue.yaml up -d

# Green 환경 실행 (무중단 배포)
docker-compose -f docker-compose-green.yaml up -d
```

#### 전체 스택 실행
```bash
# docker-compose.yml 생성
cat > docker-compose.yml << EOF
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: osm-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: fintech_osm
      MYSQL_USER: ssafy
      MYSQL_PASSWORD: ssafy
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  redis:
    image: redis:alpine
    container_name: osm-redis
    ports:
      - "6379:6379"

  backend:
    image: fintech-osm-backend:latest
    container_name: osm-backend
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: prod
    env_file:
      - .env
    depends_on:
      - mysql
      - redis

  frontend:
    image: fintech-osm-frontend:latest
    container_name: osm-frontend
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  mysql_data:
EOF

# 실행
docker-compose up -d

# 상태 확인
docker-compose ps
```

### 8.3 컨테이너 확인
```bash
# 로그 확인
docker-compose logs -f backend
docker-compose logs -f frontend

# 헬스체크
curl http://localhost:8080/health-check
curl http://localhost/health
```

---

## 9. 시연 시나리오

### 9.1 회원가입 및 로그인
1. 메인 페이지 접속: `http://localhost:5173`
2. 카카오 로그인 버튼 클릭
3. 카카오 계정으로 인증
4. 추가 정보 입력 (닉네임, 학교 선택)
5. 회원가입 완료

### 9.2 주요 기능 테스트

#### 상품(주식) 조회
1. 상품 목록 페이지 이동
2. 카테고리별 필터링
3. 상품 상세 정보 확인

#### 거래 기능
1. 상품 선택
2. 수량 입력
3. 매수/매도 실행
4. 거래 내역 확인

#### 예적금 기능
1. 예적금 상품 조회
2. 가입 신청
3. 만기 도래 시 해지

#### 퀴즈 기능
1. 일일 퀴즈 참여
2. 정답 제출
3. 포인트 획득

#### 뉴스 및 공지사항
1. 금융 뉴스 조회
2. 학교 공지사항 확인

### 9.3 관리자 기능
1. 관리자 계정 로그인
2. 상품 관리 (CRUD)
3. 사용자 관리
4. 통계 조회

---

## 10. 트러블슈팅

### 10.1 백엔드 문제

#### JWT Secret 에러
```bash
# 증상: JWT signature does not match
# 해결: JWT_SECRET 환경변수 설정 (최소 256비트)
export JWT_SECRET=your-very-long-secret-key-at-least-256-bits
```

#### 포트 충돌
```bash
# 8080 포트 사용 중
lsof -i :8080
kill -9 [PID]

# 또는 다른 포트 사용
SERVER_PORT=8081 java -jar app.jar
```

#### MySQL 연결 실패
```bash
# 증상: Communications link failure
# 해결: MySQL 서비스 확인
sudo systemctl status mysql
sudo systemctl start mysql

# 권한 확인
mysql -u ssafy -p fintech_osm
```

### 10.2 프론트엔드 문제

#### npm install 실패
```bash
# 캐시 클리어
npm cache clean --force
rm -rf node_modules package-lock.json
npm install
```

#### Vite 프록시 에러
```bash
# vite.config.ts 확인
# target이 백엔드 주소와 일치하는지 확인
proxy: {
  '/api': {
    target: 'http://localhost:8080',  # 백엔드 주소
    changeOrigin: true,
  }
}
```

### 10.3 Docker 문제

#### 이미지 빌드 실패
```bash
# 빌드 캐시 제거
docker system prune -a

# 다시 빌드
docker build --no-cache -t app:latest .
```

#### 컨테이너 간 네트워크 통신
```bash
# Docker 네트워크 확인
docker network ls

# 같은 네트워크에 있는지 확인
docker network inspect [network_name]
```

### 10.4 OAuth2 문제

#### Redirect URI mismatch
```
# Kakao Developers Console에서 Redirect URI 확인
# 등록된 URI와 정확히 일치해야 함
# http vs https, 포트 번호, 경로 모두 확인
```

#### CORS 에러
```bash
# 백엔드 WebConfig에서 CORS 설정 확인
# 프론트엔드 도메인 허용 여부 확인
```

---

## 추가 참고사항

### 로그 레벨 조정
```yaml
# application.yml에서 로그 레벨 변경
logging:
  level:
    com.a306.osm: DEBUG  # 개발시 DEBUG, 운영시 INFO
```

### 성능 모니터링
- Actuator 엔드포인트: `http://localhost:8080/actuator`
- Prometheus 메트릭: `http://localhost:8080/actuator/prometheus`
- Health Check: `http://localhost:8080/actuator/health`

### 보안 주의사항
1. 운영 환경에서는 반드시 환경 변수 사용
2. `.env` 파일은 절대 Git에 커밋하지 않음
3. JWT Secret은 충분히 긴 랜덤 문자열 사용
4. HTTPS 사용 필수 (운영 환경)

---

## 문의 및 지원

프로젝트 관련 문의사항은 다음 채널을 통해 연락 바랍니다:
- GitLab Issues: https://lab.ssafy.com/s13-webmobile1-sub2/S13P21A306/issues
- 팀 이메일: team-a306@ssafy.com

---

**작성일**: 2025-09-29
**버전**: 1.0.0
**작성자**: A306팀