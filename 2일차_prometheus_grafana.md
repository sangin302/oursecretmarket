# Prometheus & Grafana 모니터링 시스템 실전 가이드

## 0. 왜 모니터링이 필요한가?

### 0.1 모니터링 없이 운영할 때의 문제점

**"서버가 느려요"라는 신고가 들어왔을 때:**

- 모니터링 없음: 서버 접속해서 top, free, ps 명령어 실행하며 원인 찾기 (30분~1시간)
- 모니터링 있음: Grafana 대시보드에서 해당 시간대 확인 (1분)

**새벽 3시에 서버가 다운되었을 때:**

- 모니터링 없음: 아침에 출근해서야 인지
- 모니터링 있음: 알람으로 즉시 인지, 다운 직전 상황 파악 가능

**메모리 누수가 발생했을 때:**

- 모니터링 없음: OutOfMemory 에러로 서비스 중단 후 인지
- 모니터링 있음: 메모리 사용량 그래프에서 지속적 상승 패턴 조기 발견

### 0.2 Prometheus란?

**한 줄 요약**: 애플리케이션의 상태를 숫자로 수집하는 데이터베이스

**수집하는 데이터 예시:**

- JVM 메모리 사용량: 512MB → 768MB → 1024MB (메모리 누수 감지)
- API 응답시간: 평균 100ms → 갑자기 2000ms (성능 저하 감지)
- HTTP 500 에러: 0개 → 50개/분 (장애 발생 감지)
- DB 커넥션 수: 10개 중 10개 사용 (커넥션 부족 감지)

**작동 원리:**

1. Spring Boot가 `/actuator/prometheus`에서 현재 상태를 텍스트로 제공
2. Prometheus가 10초마다 이 주소를 방문해서 숫자들을 수집
3. 시간별로 저장 (예: 14:00:00 메모리 512MB, 14:00:10 메모리 520MB...)

### 0.3 Grafana란?

**한 줄 요약**: Prometheus의 숫자 데이터를 그래프로 보여주는 도구

**주요 기능:**

- 실시간 대시보드: 현재 서버 상태를 한눈에
- 시간대별 분석: "어제 오후 3시에 뭐가 문제였지?" 바로 확인
- 알람: 메모리 80% 초과 시 Slack/이메일 알림
- 여러 서버 비교: Blue/Green 환경 동시 모니터링

### 0.4 실제 활용 사례

**일상 운영:**

- 매일 아침 대시보드 확인 (5분)
- 점심시간 전후 트래픽 패턴 확인
- 퇴근 전 리소스 사용률 체크

**장애 대응:**

```
고객: "3시 15분경에 서비스가 느렸어요"
개발자: Grafana에서 3시 15분 확인
→ CPU 사용률 급증 발견
→ 동시간 API 호출량 확인
→ 특정 API가 평소보다 100배 호출됨 발견
→ 원인 파악 및 해결

```

**성능 최적화:**

- 응답시간이 느린 API Top 10 확인
- 메모리를 많이 쓰는 시간대 파악
- DB 커넥션 부족 현상 사전 발견

**배포 모니터링:**

- Blue → Green 전환 시 실시간 모니터링
- 새 버전의 메모리 사용량 비교
- 배포 후 에러율 변화 추적

## 1. 설치 및 실행

### 1.1 디렉토리 구조 생성

```bash
cd ~/nginx-test-project
mkdir -p infra/dev/monitoring
cd infra/dev/monitoring

```

**최종 디렉토리 구조:**

```
~/nginx-test-project/
├── src/                                    # Spring Boot 소스 코드
├── build.gradle                            # 빌드 설정
├── Dockerfile                              # Docker 이미지 빌드
├── application.yml                         # Spring Boot 설정 (업데이트 필요)
├── infra/dev/
│   ├── .env                               # 환경 변수 (배포 시 생성)
│   ├── monitoring/                        # 모니터링 스택 ★ 신규 생성
│   │   ├── docker-compose.yml            # Prometheus + Grafana
│   │   └── prometheus.yml                # Prometheus 설정
│   ├── docker/
│   │   ├── docker-compose-blue.yaml      # Blue 환경
│   │   └── docker-compose-green.yaml     # Green 환경
│   ├── nginx/
│   │   ├── nginx-blue.conf               # Blue용 nginx 설정 (기존)
│   │   └── nginx-green.conf              # Green용 nginx 설정 (기존)
│   └── scripts/
│       └── deploy.sh                     # Blue-Green 배포 스크립트 (기존)
└── ci/
    ├── jenkins/                          # Jenkins 파이프라인 (기존)
    └── gitlab/                           # GitLab CI 설정 (기존)

```

**파일별 위치 요약:**

- **Spring Boot 설정**: `~/nginx-test-project/application.yml` (수정 필요)
- **모니터링 설정**: `~/nginx-test-project/infra/dev/monitoring/` (신규 생성)
- **배포 스크립트**: `~/nginx-test-project/infra/dev/scripts/deploy.sh` (기존)
- **nginx 설정**: `~/nginx-test-project/infra/dev/nginx/` (기존)

### 1.2 Spring Boot 설정 강화

Spring Boot 전용 대시보드(19004번)가 제대로 동작하도록 **프로젝트 루트**의 `application.yml`을 개선합니다.

**파일 위치**: `~/nginx-test-project/application.yml`

### 전체 application.yml 파일

```yaml
spring:
  application:
    name: nginx-test
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:dev}

server:
  port: 8080
  shutdown: graceful

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus,beans,env  # Spring Boot 대시보드용 추가 엔드포인트
      base-path: /actuator
  endpoint:
    health:
      show-details: always  # 상세 헬스 정보
  metrics:
    export:
      prometheus:
        enabled: true
    tags:
      application: ${spring.application.name}
      environment: ${spring.profiles.active}
      instance: ${HOSTNAME:localhost}  # 인스턴스 식별용
    distribution:
      percentiles-histogram:
        "[http.server.requests]": true  # HTTP 요청 히스토그램
        "[jvm.gc.pause]": true         # GC 일시정지 히스토그램
      percentiles:
        "[http.server.requests]": 0.5, 0.9, 0.95, 0.99  # 응답시간 백분위수
      sla:
        "[http.server.requests]": 10ms, 50ms, 100ms, 200ms, 500ms

---
spring:
  config:
    activate:
      on-profile: production

  datasource:
    url: jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:nginx-test}?useSSL=false&serverTimezone=Asia/Seoul&characterEncoding=UTF-8
    username: ${DB_USERNAME:ssafy}
    password: ${DB_PASSWORD:ssafy}
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
      leak-detection-threshold: 60000

  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        format_sql: false
        jdbc:
          batch_size: 20
        order_inserts: true
        order_updates: true
    show-sql: false

logging:
  level:
    root: INFO
    com.example: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level [%logger{36}] - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level [%logger{36}] - %msg%n"

```

### build.gradle 의존성 확인

**파일 위치**: `~/nginx-test-project/build.gradle`

기본 Spring Boot Actuator + Micrometer 의존성이 있는지 확인:

```
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-actuator'
    runtimeOnly 'io.micrometer:micrometer-registry-prometheus'
}

```

### 1.3 모니터링 스택 파일 생성

다음 파일들을 **monitoring 디렉토리**에 생성합니다:

### docker-compose.yml

**파일 위치**: `~/nginx-test-project/infra/dev/monitoring/docker-compose.yml`

```yaml
version: '3.8'

networks:
  monitoring:
    driver: bridge

services:
  prometheus:
    image: prom/prometheus:latest
    container_name: prometheus
    networks:
      - monitoring
    ports:
      - "9090:9090"
    volumes:
      - ./prometheus.yml:/etc/prometheus/prometheus.yml
      - prometheus_data:/prometheus
    command:
      - '--config.file=/etc/prometheus/prometheus.yml'
      - '--storage.tsdb.path=/prometheus'
      - '--web.console.libraries=/usr/share/prometheus/console_libraries'
      - '--web.console.templates=/usr/share/prometheus/consoles'
    extra_hosts:
      - "host.docker.internal:host-gateway"
    restart: unless-stopped

  grafana:
    image: grafana/grafana:latest
    container_name: grafana
    networks:
      - monitoring
    ports:
      - "3000:3000"
    environment:
      - GF_SECURITY_ADMIN_USER=admin
      - GF_SECURITY_ADMIN_PASSWORD=admin123
      - GF_SERVER_ROOT_URL=https://grafana.nginx-test.store
      - GF_SERVER_SERVE_FROM_SUB_PATH=true
      - GF_LIVE_ALLOWED_ORIGINS=https://grafana.nginx-test.store
    volumes:
      - grafana_data:/var/lib/grafana
    restart: unless-stopped

volumes:
  prometheus_data:
  grafana_data:

```

### prometheus.yml

**파일 위치**: `~/nginx-test-project/infra/dev/monitoring/prometheus.yml`

```yaml
global:
  scrape_interval: 10s
  evaluation_interval: 10s

scrape_configs:
  - job_name: 'nginx-test-app'
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ['host.docker.internal:18080']
        labels:
          app: 'nginx-test'
          env: 'production'

  - job_name: 'prometheus'
    static_configs:
      - targets: ['localhost:9090']

```

### 1.4 모니터링 스택 실행

**작업 디렉토리**: `~/nginx-test-project/infra/dev/monitoring`

```bash
# 모니터링 디렉토리로 이동
cd ~/nginx-test-project/infra/dev/monitoring

# 모니터링 스택 시작
docker-compose up -d

# 상태 확인
docker ps | grep -E "prometheus|grafana"

# 정확한 네트워크 이름 확인
docker network ls | grep monitoring

# 또는 컨테이너가 연결된 네트워크 확인
docker inspect prometheus | grep NetworkMode
docker inspect grafana | grep NetworkMode

```

- **현재 상황**: `monitoring_monitoring` = `monitoring(프로젝트명)` + `monitoring(네트워크명)`
    
    ![image.png](attachment:e9c6d4d1-5adf-471b-bb3a-09d8775d75f8:image.png)
    
    - 현재 위치: `~/nginx-test-project/infra/dev/monitoring`
    - 프로젝트명: `monitoring` (디렉토리명)
    - **네트워크명**: docker-compose.yml의 `networks` 섹션에서 정의

**Spring Boot 애플리케이션 재빌드 (설정 변경 시):**

```bash
# 프로젝트 루트로 이동
cd ~/nginx-test-project

# application.yml 수정 후 애플리케이션 재빌드
./gradlew clean build
docker build -t nginx-test:latest .

# Blue-Green 배포 실행
cd infra/dev
./scripts/deploy.sh

```

## 2. Grafana 초기 설정

### 2.1 Grafana 접속

1. 브라우저에서 https://grafana.nginx-test.store 접속
2. 로그인: `admin` / `admin123`
3. 첫 로그인 시 비밀번호 변경 (선택사항)

### 2.2 Prometheus 데이터 소스 연결

1. 좌측 메뉴 → Connections → Data sources
2. "Add data source" 클릭
    
    ![image.png](attachment:79982574-82f1-4e5f-a248-c2ebca13b2cd:image.png)
    
3. Prometheus 선택
    
    ![image.png](attachment:5fc8912f-1f13-47e4-9cc7-ab2bffa4c5c0:image.png)
    
4. 다음 설정 입력:
    - **Name**: `Prometheus`
    - **URL**: `http://prometheus:9090` (중요: localhost가 아님)
    - **Access**: Server (default)
        
        ![screencapture-grafana-nginx-test-store-connections-datasources-edit-cewhi6mnqkv0gf-2025-08-30-02_52_38 (1).png](attachment:dfa5c83e-3fab-4e19-8bf8-46cd4cb93a22:screencapture-grafana-nginx-test-store-connections-datasources-edit-cewhi6mnqkv0gf-2025-08-30-02_52_38_(1).png)
        
5. "Save & Test" 클릭
6. "Data source is working" 메시지 확인

**주의사항**: Docker Compose 네트워크에서는 컨테이너간 통신에 서비스명을 사용해야 합니다. `localhost:9090`이 아닌 `prometheus:9090`을 사용하는 이유:

- Grafana 컨테이너에서 `localhost`는 Grafana 자신을 의미
- `prometheus`는 Docker Compose가 자동으로 생성하는 DNS 이름
- 같은 네트워크의 컨테이너들은 서비스명으로 서로 통신 가능

## 3. 대시보드 만들기

### 3.1 Spring Boot 전용 대시보드 Import (권장)

**Spring Boot 3.x Statistics 대시보드**는 Spring Boot 애플리케이션을 위해 특별히 설계된 완성형 대시보드입니다.

**제공하는 메트릭:**

- JVM 메모리 사용량 (Heap, Non-heap, 세대별 메모리)
- 가비지 컬렉션 성능 지표
- HTTP 요청 메트릭 (응답시간, 처리량, 에러율)
- 스레드 풀 상태 및 활성 스레드 수
- 데이터베이스 커넥션 풀 메트릭
- Tomcat/Undertow 서버 메트릭
- 시스템 CPU 및 디스크 사용량

**Import 방법:**

1. 좌측 메뉴 → Dashboards → Import
    
    ![image.png](attachment:fe9dfefa-637b-4926-9db1-d99470f342f6:image.png)
    
2. "Import via grafana.com"에 `19004` 입력
    
    ![image.png](attachment:35312961-9639-4e64-848f-44c517da5a7e:image.png)
    
3. Load 클릭
4. Prometheus 데이터 소스 선택
    
    ![image.png](attachment:0adc3219-c31b-4480-ba32-0555ff8a6d1f:image.png)
    
5. Import 클릭
    
    ![image.png](attachment:7ca7917c-0d74-4228-b242-7cec71c07882:image.png)
    

### 3.2 커스텀 대시보드 생성 (선택사항)

Spring Boot 대시보드 외에 추가로 필요한 패널이 있다면:

1. 좌측 메뉴 → Dashboards → New → New dashboard
2. "Add visualization" 클릭

### 실용적인 패널 예시

### 메모리 사용률 게이지

1. Query 입력:
    
    ```
    (jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"}) * 100
    
    ```
    
2. Visualization: Gauge
3. Panel options → Title: "JVM 힙 메모리 사용률"
4. Field → Unit: Percent (0-100)
5. Thresholds:
    - 70 (노란색 경고)
    - 85 (빨간색 위험)

### API 요청 그래프

1. Query 입력:
    
    ```
    rate(http_server_requests_seconds_count[5m])
    
    ```
    
2. Visualization: Time series
3. Panel options → Title: "API 요청량 (req/sec)"
4. Legend: `{{method}} {{uri}}`

### 현재 활성 환경 표시

1. Query A (Blue):
    
    ```
    up{container_name="nginx-test-blue"}
    
    ```
    
2. Query B (Green):
    
    ```
    up{container_name="nginx-test-green"}
    
    ```
    
3. Visualization: Stat
4. Value options → Show: Last

## 4. 실무에서 사용하는 쿼리

### 4.1 Explore 메뉴에서 테스트

좌측 메뉴 → Explore → Prometheus 선택

### 기본 상태 확인

```
# 애플리케이션이 살아있는가? (1=정상, 0=다운)
up{job="nginx-test-app"}

# 현재 메모리 사용량 (MB 단위)
jvm_memory_used_bytes{area="heap"} / 1024 / 1024

# 스레드 개수
jvm_threads_live_threads

```

### 성능 메트릭

```
# 최근 5분간 총 API 호출 수
increase(http_server_requests_seconds_count[5m])

# 평균 응답 시간 (초)
rate(http_server_requests_seconds_sum[5m]) / rate(http_server_requests_seconds_count[5m])

# 5xx 에러 발생 수
http_server_requests_seconds_count{status=~"5.."}

```

### Blue-Green 배포 모니터링

```
# 두 환경의 메모리 비교
jvm_memory_used_bytes{area="heap", container_name=~"nginx-test-.*"}

# 어느 환경이 활성화되어 있는가
up{container_name=~"nginx-test-.*"}

```

## 5. 운영 중 확인 사항

### 5.1 매일 확인

```bash
# Prometheus가 메트릭을 잘 수집하는지
curl -s http://localhost:9090/api/v1/targets | jq '.data.activeTargets[] | {job: .job, health: .health}'

# 실제 메트릭이 나오는지
curl -s http://localhost:18080/actuator/prometheus | head -20

```

### 5.2 문제 해결

### 일반적인 문제들

**Prometheus 타겟이 DOWN 상태일 때:**

```bash
# 로그 확인
docker logs prometheus --tail 50

# 실제 엔드포인트 확인
curl http://localhost:18080/actuator/prometheus

# 네트워크 연결 확인
docker exec -it prometheus wget -qO- http://host.docker.internal:18080/actuator/prometheus

```

**Grafana에서 "No data" 표시될 때:**

```bash
# Grafana 로그 확인
docker logs grafana --tail 50

# 데이터 소스 연결 테스트
docker exec -it grafana wget -qO- http://prometheus:9090/api/v1/targets

```

**Docker Compose 네트워킹 문제:**

```bash
# 컨테이너들이 같은 네트워크에 있는지 확인
docker network inspect monitoring_default

# DNS 해석 테스트
docker exec -it grafana nslookup prometheus
docker exec -it prometheus nslookup grafana

```

## 6. 배포 시 모니터링 절차

### 6.1 배포 전

1. Grafana 대시보드 열어두기
2. 현재 메모리, CPU 상태 확인
3. 현재 활성 환경 확인 (Blue or Green)

### 6.2 배포 중

1. 새 환경이 시작되는 시점 확인
2. 두 환경의 메모리 사용량 비교
3. 에러율 급증 여부 확인

### 6.3 배포 후

1. 이전 환경이 정상 종료되었는지 확인
2. 새 환경의 메트릭이 정상인지 확인
3. 최소 5분간 모니터링 지속

## 7. 유용한 팁

### 7.1 대시보드 백업

1. Dashboard settings → JSON Model
2. JSON 복사하여 파일로 저장
3. 복원 시 Import → Upload JSON file

### 7.2 시간 범위 조정

- Last 5 minutes: 실시간 모니터링
- Last 1 hour: 최근 동향 파악
- Last 24 hours: 일간 패턴 분석

### 7.3 변수 사용 (선택사항)

환경별 필터링이나 동적 대시보드가 필요한 경우에만 사용:

1. Dashboard settings → Variables
2. New variable 추가
3. Query: `label_values(container_name)`
4. 패널 쿼리에서 `$container_name` 사용

**사용 시기**: Blue-Green 환경을 별도로 모니터링하거나 여러 서비스를 한 대시보드에서 관리할 때

## 8. 핵심 요약

**Prometheus가 하는 일**: Spring Boot의 `/actuator/prometheus` 엔드포인트를 10초마다 방문해서 숫자들을 수집

**Grafana가 하는 일**: Prometheus에 저장된 숫자들을 가져와서 그래프로 표시

**Docker 네트워킹**:

- 컨테이너간 통신은 서비스명 사용 (`prometheus:9090`)
- 호스트 접근은 `host.docker.internal` 사용
- 외부 접근은 포트 매핑으로 해결

**실무 활용**:

- 아침: 대시보드 확인하여 야간 이상 없었는지 체크
- 배포: Blue-Green 전환 시 실시간 모니터링
- 장애: 문제 발생 시점의 메트릭 분석
- 성능: 느려졌다는 신고 받으면 해당 시간대 확인

## 9. 도입 후 기대효과

### 9.1 운영 효율성 향상

- **장애 대응 시간**: 평균 1시간 → 10분 (6배 단축)
- **원인 파악**: 추측 → 데이터 기반 분석
- **사전 예방**: 장애 발생 후 대응 → 패턴 감지로 사전 조치

### 9.2 비용 절감

- 불필요한 스케일업 방지 (실제 사용률 기반 결정)
- 새벽 장애 대응 비용 감소
- 성능 최적화로 서버 자원 효율화

### 9.3 팀 협업 개선

- 개발자: "메모리 누수 있는 것 같은데..." → "14시부터 메모리가 지속 상승합니다"
- 운영팀: 대시보드 공유로 상황 파악
- 경영진: 서비스 안정성 지표 시각화

모든 설정은 파일로 관리되므로 백업과 이전이 쉽습니다.

## 10. 고급 모니터링 기능 (선택사항)

### 10.1 분산 추적을 위한 Zipkin

**Zipkin이란?**
분산 추적 시스템으로, 마이크로서비스 환경에서 요청이 여러 서비스를 거치는 과정을 추적하고 시각화하는 도구입니다.

**주요 기능:**

- 요청 추적: 단일 요청이 여러 서비스를 거치는 전체 경로 추적
- 성능 분석: 각 구간별 응답시간 측정 및 병목 지점 식별
- 의존성 시각화: 서비스간 호출 관계 다이어그램
- 에러 추적: 실패한 요청의 전체 경로와 원인 파악

**현재 프로젝트 적용 고려사항:**

- **장점**: Blue-Green 배포시 두 환경간 성능 비교 가능, API 응답시간 병목 구간 식별
- **단점**: 현재 단일 애플리케이션이므로 분산 추적의 핵심 가치 제한적, 추가 복잡성 및 리소스 사용

**권장사항**: 현재 단일 애플리케이션 환경에서는 **Spring Boot 대시보드만 사용**하고, 향후 마이크로서비스로 확장할 때 Zipkin 도입을 고려하는 것이 효율적입니다.

### Zipkin 적용 방법

**docker-compose.yml에 추가:**

```yaml
zipkin:
  container_name: zipkin
  image: openzipkin/zipkin:latest
  ports:
    - "9411:9411"
  networks:
    - monitoring

```

**Spring Boot application.yml에 추가:**

```yaml
management:
  zipkin:
    tracing:
      endpoint: http://zipkin:9411/api/v2/spans
  tracing:
    sampling:
      probability: 1.0

```

### 10.2 고급 알림 시스템

**목적:**

- 임계값 모니터링: 특정 조건 달성 시 알림 발생
- 장애 예방: 문제 발생 전 사전 경고
- 운영 자동화: 수동 모니터링 부담 감소

**alert-rules.yml 생성:**

**파일 위치**: `~/nginx-test-project/infra/dev/monitoring/alert-rules.yml`

```yaml
groups:
  - name: nginx-test-alerts
    rules:
      - alert: HighMemoryUsage
        expr: (jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"}) * 100 > 80
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "High JVM heap memory usage"
          description: "JVM heap memory usage is above 80% for more than 5 minutes."

      - alert: HighResponseTime
        expr: histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m])) > 1
        for: 2m
        labels:
          severity: warning
        annotations:
          summary: "High API response time"
          description: "95th percentile response time is above 1 second."

      - alert: HighErrorRate
        expr: rate(http_server_requests_seconds_count{status=~"5.."}[5m]) > 0.1
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "High error rate detected"
          description: "Error rate is above 10% for more than 1 minute."

      - alert: ApplicationDown
        expr: up{job="nginx-test-app"} == 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "Application is down"
          description: "nginx-test application has been down for more than 1 minute."

```

**docker-compose.yml 수정 (알림 규칙 적용):**

```yaml
prometheus:
  volumes:
    - ./prometheus.yml:/etc/prometheus/prometheus.yml
    - ./alert-rules.yml:/etc/prometheus/alert-rules.yml  # 추가
  command:
    - '--config.file=/etc/prometheus/prometheus.yml'
    - '--web.enable-rule-api'  # 추가

```

### 10.3 Grafana 프로비저닝 자동화

**프로비저닝이란?**
Grafana가 시작될 때 자동으로 데이터 소스와 대시보드를 설정하는 기능입니다.

**장점:**

- 자동화: 컨테이너 재시작 시 설정 자동 복원
- 버전 관리: 설정을 코드로 관리 가능
- 환경 일관성: dev/staging/production 동일 설정 보장

**디렉토리 구조 생성:**

```bash
mkdir -p ~/nginx-test-project/infra/dev/monitoring/grafana/provisioning/datasources
mkdir -p ~/nginx-test-project/infra/dev/monitoring/grafana/provisioning/dashboards

```

**grafana/provisioning/datasources/prometheus.yml:**

```yaml
apiVersion: 1

datasources:
  - name: Prometheus
    type: prometheus
    access: proxy
    url: http://prometheus:9090
    isDefault: true
    editable: true
    jsonData:
      timeInterval: 15s

```

**grafana/provisioning/dashboards/dashboard.yml:**

```yaml
apiVersion: 1

providers:
  - name: 'default'
    orgId: 1
    folder: ''
    type: file
    disableDeletion: false
    updateIntervalSeconds: 10
    allowUiUpdates: true
    options:
      path: /etc/grafana/provisioning/dashboards

```

**docker-compose.yml에 프로비저닝 추가:**

```yaml
grafana:
  volumes:
    - grafana_data:/var/lib/grafana
    - ./grafana/provisioning:/etc/grafana/provisioning

```

### 10.4 성능 최적화 설정

**prometheus.yml 고급 설정:**

```yaml
global:
  scrape_interval: 15s
  evaluation_interval: 15s
  external_labels:
    monitor: 'nginx-test-monitor'

rule_files:
  - "alert-rules.yml"

scrape_configs:
  - job_name: 'nginx-test-app'
    metrics_path: /actuator/prometheus
    scrape_interval: 10s
    static_configs:
      - targets: ['host.docker.internal:18080']
        labels:
          app: 'nginx-test'
          env: 'production'
          service: 'web-api'

  - job_name: 'prometheus'
    static_configs:
      - targets: ['localhost:9090']

  # Blue-Green 환경별 메트릭 수집
  - job_name: 'nginx-test-blue'
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ['host.docker.internal:8081']
        labels:
          app: 'nginx-test'
          env: 'production'
          deployment: 'blue'

  - job_name: 'nginx-test-green'
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ['host.docker.internal:8082']
        labels:
          app: 'nginx-test'
          env: 'production'
          deployment: 'green'

```

**고급 docker-compose.yml:**

```yaml
version: '3.8'

networks:
  monitoring:
    driver: bridge
    name: monitoring_network

services:
  prometheus:
    image: prom/prometheus:latest
    container_name: prometheus
    networks:
      - monitoring
    ports:
      - "9090:9090"
    volumes:
      - ./prometheus.yml:/etc/prometheus/prometheus.yml
      - ./alert-rules.yml:/etc/prometheus/alert-rules.yml
      - prometheus_data:/prometheus
    command:
      - '--config.file=/etc/prometheus/prometheus.yml'
      - '--storage.tsdb.path=/prometheus'
      - '--web.console.libraries=/usr/share/prometheus/console_libraries'
      - '--web.console.templates=/usr/share/prometheus/consoles'
      - '--web.enable-lifecycle'
      - '--web.enable-rule-api'
      - '--storage.tsdb.retention.time=30d'
    extra_hosts:
      - "host.docker.internal:host-gateway"
    restart: unless-stopped

  grafana:
    image: grafana/grafana:latest
    container_name: grafana
    networks:
      - monitoring
    ports:
      - "3000:3000"
    environment:
      - GF_SECURITY_ADMIN_USER=admin
      - GF_SECURITY_ADMIN_PASSWORD=admin123
      - GF_SERVER_ROOT_URL=https://grafana.nginx-test.store
      - GF_SERVER_SERVE_FROM_SUB_PATH=true
      - GF_LIVE_ALLOWED_ORIGINS=https://grafana.nginx-test.store
      - GF_FEATURE_TOGGLES_ENABLE=ngalert
      - GF_UNIFIED_ALERTING_ENABLED=true
    volumes:
      - grafana_data:/var/lib/grafana
      - ./grafana/provisioning:/etc/grafana/provisioning
    restart: unless-stopped

  zipkin:
    container_name: zipkin
    image: openzipkin/zipkin:latest
    networks:
      - monitoring
    ports:
      - "9411:9411"
    restart: unless-stopped

volumes:
  prometheus_data:
    driver: local
  grafana_data:
    driver: local

```

이러한 고급 기능들은 기본 모니터링 시스템이 안정적으로 운영된 후 필요에 따라 단계적으로 도입하는 것을 권장합니다.

## 11. 구현 중 에러 해결

### 11.1 grafana data sources > prometheus url 설정

- 문제
    - prometheus server Url 값이 유효하지 않다고 함
- 문제 원인
    - ec2의 포트 연결 안됨
        
        ```bash
        ubuntu@ip-172-31-36-228:~$ sudo ufw status
        Status: active
        
        To                         Action      From
        --                         ------      ----
        22/tcp                     ALLOW       Anywhere
        80/tcp                     ALLOW       Anywhere
        443/tcp                    ALLOW       Anywhere
        8080                       ALLOW       3.36.198.230
        3000                       ALLOW       3.36.198.230
        9090                       ALLOW       3.36.198.230
        3306/tcp                   ALLOW       Anywhere
        8080/tcp                   ALLOW       Anywhere
        3000/tcp                   ALLOW       Anywhere
        22/tcp (v6)                ALLOW       Anywhere (v6)
        80/tcp (v6)                ALLOW       Anywhere (v6)
        443/tcp (v6)               ALLOW       Anywhere (v6)
        3306/tcp (v6)              ALLOW       Anywhere (v6)
        8080/tcp (v6)              ALLOW       Anywhere (v6)
        3000/tcp (v6)              ALLOW       Anywhere (v6)
        
        ubuntu@ip-172-31-36-228:~$ sudo ufw allow from 172.0.0.0/8 to any port 9090
        Rule added
        ubuntu@ip-172-31-36-228:~$ sudo ufw status # 방화벽 상태 확인
        Status: active
        
        To                         Action      From
        --                         ------      ----
        22/tcp                     ALLOW       Anywhere
        80/tcp                     ALLOW       Anywhere
        443/tcp                    ALLOW       Anywhere
        8080                       ALLOW       3.36.198.230
        3000                       ALLOW       3.36.198.230
        9090                       ALLOW       3.36.198.230
        3306/tcp                   ALLOW       Anywhere
        8080/tcp                   ALLOW       Anywhere
        3000/tcp                   ALLOW       Anywhere
        9090                       ALLOW       172.0.0.0/8
        22/tcp (v6)                ALLOW       Anywhere (v6)
        80/tcp (v6)                ALLOW       Anywhere (v6)
        443/tcp (v6)               ALLOW       Anywhere (v6)
        3306/tcp (v6)              ALLOW       Anywhere (v6)
        8080/tcp (v6)              ALLOW       Anywhere (v6)
        3000/tcp (v6)              ALLOW       Anywhere (v6)
        ```
        
        - prometheus container에서
            
            ## 트래픽 흐름
            
            **출발지**: `172.0.0.0/8` 네트워크 범위의 모든 IP 주소
            
            - 172.0.0.1 ~ 172.255.255.254 범위의 모든 주소
            
            **목적지**: 현재 서버(EC2)의 9090 포트
            
            ## 구체적인 허용 대상
            
            **Docker 네트워크에서의 접근**:
            
            - Docker 브리지 네트워크 (보통 172.17.0.0/16)
            - Docker Compose 네트워크 (예: 172.20.0.0/16)
            - 사용자 정의 Docker 네트워크들
            
            **실제 적용 사례**:
            
            `Grafana 컨테이너 (172.20.0.2) → EC2 호스트:9090 (Prometheus)
            다른 Docker 컨테이너들 → EC2 호스트:9090`
            
            Prometheus의 9090 포트는 **Prometheus 자체의 기본 포트**입니다. 명시적으로 설정한 코드는 없습니다.
            
            ## 기본 포트 설정
            
            **Prometheus 공식 이미지의 기본값:**
            
            - Prometheus는 기본적으로 9090 포트에서 웹 UI와 API를 제공
            - 이는 Prometheus의 표준 포트
            
            ## 현재 docker-compose.yml에서
            
            ```bash
            prometheus:
              image: prom/prometheus:latest
              *# ports 설정이 없음 - 기본 9090 포트 사용*
              command:
                - '--config.file=/etc/prometheus/prometheus.yml'
                *# --web.listen-address 옵션이 없으면 기본값 0.0.0.0:9090 사용*
            ```
            
            ## 포트를 명시적으로 변경하려면
            
            만약 다른 포트로 변경하고 싶다면:
            
            ```bash
            command:
              - '--config.file=/etc/prometheus/prometheus.yml'
              - '--web.listen-address=0.0.0.0:9091'  *# 9091로 변경 예시*
            ```
            
            ## 확인 방법
            
            ```bash
            *# Prometheus 컨테이너의 기본 설정 확인*
            docker logs prometheus | grep "listening"
            ```
            
            결론적으로, 9090 포트는 Prometheus의 기본 설정이며 별도로 설정하지 않았습니다. `network_mode: host` 때문에 EC2의 9090 포트에서 직접 서비스되고 있는 상황입니다.