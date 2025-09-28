# 3. 데이터베이스 덤프 파일 가이드

## 목차
1. [데이터베이스 스키마 생성](#1-데이터베이스-스키마-생성)
2. [덤프 파일 생성 방법](#2-덤프-파일-생성-방법)
3. [덤프 파일 가져오기](#3-덤프-파일-가져오기)
4. [MySQL Workbench 사용법](#4-mysql-workbench-사용법)
5. [초기 데이터 설정](#5-초기-데이터-설정)

---

## 1. 데이터베이스 스키마 생성

### 1.1 JPA를 통한 자동 스키마 생성

#### 개발 환경 (H2)
```yaml
# application-dev.yml
spring:
  jpa:
    hibernate:
      ddl-auto: create  # 애플리케이션 시작 시 스키마 자동 생성
```

#### 운영 환경 (MySQL)
```yaml
# application-prod.yml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # 스키마 검증만 수행
      # 최초 실행 시 create 또는 create-drop 사용 가능
```

### 1.2 JPA 엔티티 기반 테이블 구조

#### 주요 테이블 목록
| 테이블명 | 설명 | 주요 컬럼 |
|---------|------|----------|
| users | 사용자 정보 | user_id, email, nickname, school_id |
| schools | 학교 정보 | school_id, name, region, type |
| products | 상품(주식) 정보 | product_id, name, price, category |
| trade_history | 거래 내역 | trade_id, user_id, product_id, quantity |
| deposits | 예적금 | deposit_id, user_id, amount, interest_rate |
| quiz | 퀴즈 | quiz_id, question, answer, type |
| quiz_answer | 퀴즈 답변 | answer_id, quiz_id, user_id, is_correct |
| news | 뉴스 | news_id, title, content, category |
| notifications | 알림 | notification_id, user_id, message, type |
| advertisements | 광고 | ad_id, title, image_url, link |
| comments | 댓글 | comment_id, user_id, content |
| tax | 세금 정보 | tax_id, user_id, amount, type |
| tax_bracket | 세금 구간 | bracket_id, min_amount, max_amount, rate |

---

## 2. 덤프 파일 생성 방법

### 2.1 스키마만 덤프 (구조만)

```bash
# MySQL 명령줄 사용
mysqldump -u root -p --no-data fintech_osm > schema_only.sql

# 특정 사용자로 덤프
mysqldump -u ssafy -p --no-data fintech_osm > schema_only.sql

# 테이블 생성문만 포함 (DROP문 제외)
mysqldump -u ssafy -p --no-data --skip-add-drop-table fintech_osm > schema_create_only.sql
```

### 2.2 데이터 포함 덤프 (구조 + 데이터)

```bash
# 전체 데이터베이스 덤프
mysqldump -u ssafy -p fintech_osm > fintech_osm_full_dump.sql

# 특정 테이블만 덤프
mysqldump -u ssafy -p fintech_osm users schools products > selected_tables.sql

# 압축하여 덤프
mysqldump -u ssafy -p fintech_osm | gzip > fintech_osm_dump.sql.gz
```

### 2.3 JPA로 스키마 생성 후 덤프

```bash
# 1. 임시로 ddl-auto를 create로 변경
cd BE/S13P21A306
vi src/main/resources/application-prod.yml
# ddl-auto: create 로 수정

# 2. 애플리케이션 실행하여 스키마 생성
./gradlew bootRun --args='--spring.profiles.active=prod'

# 3. 스키마 생성 확인 후 애플리케이션 종료
# Ctrl + C

# 4. 생성된 스키마 덤프
mysqldump -u ssafy -p --no-data fintech_osm > jpa_generated_schema.sql

# 5. ddl-auto를 다시 validate로 변경
vi src/main/resources/application-prod.yml
# ddl-auto: validate 로 수정
```

---

## 3. 덤프 파일 가져오기

### 3.1 명령줄에서 Import

```bash
# 데이터베이스 생성 후 import
mysql -u root -p << EOF
CREATE DATABASE IF NOT EXISTS fintech_osm CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT ALL PRIVILEGES ON fintech_osm.* TO 'ssafy'@'localhost';
FLUSH PRIVILEGES;
EOF

# 덤프 파일 import
mysql -u ssafy -p fintech_osm < fintech_osm_dump.sql

# 압축된 덤프 파일 import
gunzip < fintech_osm_dump.sql.gz | mysql -u ssafy -p fintech_osm
```

### 3.2 데이터베이스 초기화 후 Import

```bash
# 기존 데이터베이스 삭제 및 재생성
mysql -u root -p << EOF
DROP DATABASE IF EXISTS fintech_osm;
CREATE DATABASE fintech_osm CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT ALL PRIVILEGES ON fintech_osm.* TO 'ssafy'@'localhost';
FLUSH PRIVILEGES;
EOF

# 덤프 파일 import
mysql -u ssafy -p fintech_osm < fintech_osm_dump.sql
```

---

## 4. MySQL Workbench 사용법

### 4.1 덤프 파일 내보내기 (Export)

#### GUI를 통한 Export
1. **MySQL Workbench** 실행
2. 데이터베이스 연결 (Connection) 선택
3. 메뉴: **Server** → **Data Export**

#### Export 설정
```
1. Tables to Export:
   ☑ fintech_osm (모든 테이블 선택)

2. Export Options:
   ◉ Dump Structure and Data
   ○ Dump Data Only
   ○ Dump Structure Only

3. Objects to Export:
   ☑ Dump Stored Procedures and Functions
   ☑ Dump Events
   ☑ Dump Triggers

4. Export to:
   ◉ Export to Self-Contained File
   파일명: fintech_osm_dump.sql

5. Advanced Options:
   ☑ Create Dump in a Single Transaction
   ☑ Include Create Schema
```

#### Export 실행
```
Start Export 클릭 → 진행 상황 확인 → Export 완료
```

### 4.2 덤프 파일 가져오기 (Import)

#### GUI를 통한 Import
1. **MySQL Workbench** 실행
2. 데이터베이스 연결 선택
3. 메뉴: **Server** → **Data Import**

#### Import 설정
```
1. Import from Disk:
   ◉ Import from Self-Contained File
   파일 선택: fintech_osm_dump.sql

2. Default Target Schema:
   ○ New... (새 스키마 생성)
   ◉ fintech_osm (기존 스키마 사용)

3. Import Options:
   ☑ Dump Structure and Data

4. Import Progress:
   Start Import 클릭
```

### 4.3 스키마 비교 및 동기화

#### Model 동기화
1. **Database** → **Reverse Engineer**
2. 현재 스키마를 Model로 변환
3. **Database** → **Synchronize Model**
4. 변경사항 확인 및 적용

---

## 5. 초기 데이터 설정

### 5.1 학교 데이터 Import

#### CSV 파일 위치
```
BE/S13P21A306/src/main/resources/data/schools.csv
```

#### 자동 Import (Spring Boot)
```java
// DataInitializerConfig.java
@Configuration
public class DataInitializerConfig {
    @Bean
    CommandLineRunner run(SchoolImportService service, SchoolRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                service.importSchoolsFromCsv("data/schools.csv");
            }
        };
    }
}
```

#### 수동 Import (MySQL)
```sql
-- CSV 파일을 MySQL로 직접 import
LOAD DATA LOCAL INFILE '/path/to/schools.csv'
INTO TABLE schools
FIELDS TERMINATED BY ','
ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 ROWS
(school_code, name, type, region, address);
```

### 5.2 샘플 데이터 SQL

```sql
-- 샘플 사용자 데이터
INSERT INTO users (email, nickname, password, provider, school_id) VALUES
('test1@test.com', '테스트1', '$2a$10$...', 'LOCAL', 1),
('test2@test.com', '테스트2', '$2a$10$...', 'LOCAL', 1);

-- 샘플 상품 데이터
INSERT INTO products (name, price, quantity, category, description) VALUES
('삼성전자', 70000, 1000, 'TECH', '대한민국 대표 IT 기업'),
('SK하이닉스', 120000, 500, 'TECH', '메모리 반도체 전문 기업'),
('현대자동차', 180000, 800, 'AUTO', '글로벌 자동차 제조사');

-- 샘플 퀴즈 데이터
INSERT INTO quiz (question, answer, type, points) VALUES
('주식의 최소 거래 단위는?', '1주', 'MULTIPLE_CHOICE', 10),
('코스피 지수는 무엇의 약자인가?', 'Korea Composite Stock Price Index', 'SHORT_ANSWER', 20);

-- 샘플 뉴스 데이터
INSERT INTO news (title, content, category, created_at) VALUES
('연준 금리 동결 결정', '미국 연방준비제도가 기준금리를...', 'ECONOMY', NOW()),
('삼성전자 3분기 실적 발표', '삼성전자가 3분기 영업이익...', 'STOCK', NOW());
```

### 5.3 덤프 파일 구조 예시

```sql
-- fintech_osm_dump.sql 구조
-- MySQL dump 10.13  Distrib 8.0.33

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET TIME_ZONE='+00:00' */;

--
-- Database: `fintech_osm`
--
CREATE DATABASE IF NOT EXISTS `fintech_osm`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE `fintech_osm`;

--
-- Table structure for table `users`
--
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(255) NOT NULL,
  `password` varchar(255),
  `nickname` varchar(100),
  `profile_image` varchar(500),
  `provider` varchar(50),
  `school_id` bigint,
  `created_at` timestamp DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `UK_email` (`email`),
  KEY `FK_school` (`school_id`),
  CONSTRAINT `FK_school` FOREIGN KEY (`school_id`) REFERENCES `schools` (`school_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--
LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
-- 데이터 삽입문
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
```

---

## 덤프 파일 관리 팁

### 버전 관리
```bash
# 날짜별 덤프 파일 생성
mysqldump -u ssafy -p fintech_osm > fintech_osm_$(date +%Y%m%d).sql

# Git LFS로 대용량 덤프 파일 관리
git lfs track "*.sql"
git add .gitattributes
git add fintech_osm_dump.sql
git commit -m "Add database dump"
```

### 자동 백업 스크립트
```bash
#!/bin/bash
# backup_db.sh

DB_USER="ssafy"
DB_PASS="ssafy"
DB_NAME="fintech_osm"
BACKUP_DIR="/backup/mysql"
DATE=$(date +%Y%m%d_%H%M%S)

# 백업 실행
mysqldump -u $DB_USER -p$DB_PASS $DB_NAME | gzip > $BACKUP_DIR/backup_$DATE.sql.gz

# 30일 이상된 백업 삭제
find $BACKUP_DIR -name "backup_*.sql.gz" -mtime +30 -delete
```

### 덤프 파일 검증
```bash
# 덤프 파일 구문 검증
mysql -u ssafy -p --execute="source fintech_osm_dump.sql" --batch --skip-column-names 2>&1 | grep -E "ERROR"

# 테이블 수 확인
grep -c "CREATE TABLE" fintech_osm_dump.sql
```

---

**작성일**: 2025-09-29
**버전**: 1.0.0