# [실습] 하나의 EC2에서 백엔드 서버 2개를 로드 밸런싱 시키기

## ✅ 구현하고자 하는 인프라 구성

![image.png](attachment:4caed2af-5055-493b-b436-dbd346b2d80b:image.png)

```
[사용자]
    ↓
[Nginx - 로드 밸런서]
    ├→ [Spring Boot :8080]
    └→ [Spring Boot :8081]

```

### 🎯 실습 목표

하나의 EC2 인스턴스에서 2개의 Spring Boot 서버를 실행하고, Nginx를 사용하여 트래픽을 분산시킵니다.

---

## 1️⃣ EC2에 백엔드 서버(Spring Boot) 2개 띄우기

현재 8080번 포트에는 Spring Boot 서버를 이전에 실행시켜둔 상태이니, 8081번 포트에 추가적으로 Spring Boot를 띄울 수 있도록 하자.

### 8081 포트에 두 번째 서버 실행

```bash
$ cd ~/nginx-backend-springboot/build/libs
$ nohup java -jar nginx-backend-springboot-0.0.1-SNAPSHOT.jar --server.port=8081 &

```

> 💡 --server.port=8081: Spring Boot 실행 시 포트를 변경하는 옵션
> 

### 실행 로그 확인

```bash
# 8081 포트 서버의 로그 확인
$ tail -f nohup.out

```

---

## 2️⃣ 8080번 포트, 8081번 포트에 Spring Boot 서버가 잘 띄워졌는지 확인하기

### 포트 확인

```bash
$ lsof -i:8080
$ lsof -i:8081

```

### 예상 출력

![image.png](attachment:7ca39d22-72da-45f8-a89f-53cee6fea3fa:image.png)

```
COMMAND   PID   USER   FD   TYPE DEVICE SIZE/OFF NODE NAME
java    12345  ubuntu  xx   IPv6  xxxxx      0t0  TCP *:8080 (LISTEN)
java    12346  ubuntu  xx   IPv6  xxxxx      0t0  TCP *:8081 (LISTEN)

```

### API 테스트

```bash
# 각 서버가 응답하는지 확인
$ curl <http://localhost:8080>
$ curl <http://localhost:8081>

```

---

## 3️⃣ Nginx 설정 변경하기

### 설정 파일 수정

`/etc/nginx/conf.d/websites/api.jscode.p-e.kr.conf`

```bash
limit_req_zone $binary_remote_addr zone=mylimit:10m rate=3r/s;

# 로드 밸런싱 대상 서버들을 upstream이라는 그룹으로 묶음
# upstream 그룹의 이름은 backend라고 지정
upstream backend {
    server localhost:8080;
    server localhost:8081;
}

server {
    limit_req zone=mylimit;
    limit_req_status 429;
    server_name api.jscode.p-e.kr;

    # upstream 그룹에서 지정한 서버들로 요청이 분산됨
    location / {
        proxy_pass <http://backend>;

        # 프록시 헤더 설정 (권장)
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    listen 443 ssl; # managed by Certbot
    ssl_certificate /etc/letsencrypt/live/api.jscode.p-e.kr/fullchain.pem; # managed by Certbot
    ssl_certificate_key /etc/letsencrypt/live/api.jscode.p-e.kr/privkey.pem; # managed by Certbot
    include /etc/letsencrypt/options-ssl-nginx.conf; # managed by Certbot
    ssl_dhparam /etc/letsencrypt/ssl-dhparams.pem; # managed by Certbot
}

server {
    if ($host = api.jscode.p-e.kr) {
        return 301 https://$host$request_uri;
    } # managed by Certbot

    listen 80;
    server_name api.jscode.p-e.kr;
    return 404; # managed by Certbot
}

```

### 📌 핵심 변경사항

| 변경 전 | 변경 후 |
| --- | --- |
| `proxy_pass <http://localhost:8080>;` | `proxy_pass <http://backend>;` |
| - | `upstream backend { ... }` 추가 |

---

## 4️⃣ 변경된 Nginx 설정 적용시키기

### 설정 검증 및 적용

```bash
# Nginx 설정 파일 중 문법 에러가 있는지 체크
$ sudo nginx -t

# 성공 메시지
nginx: the configuration file /etc/nginx/nginx.conf syntax is ok
nginx: configuration file /etc/nginx/nginx.conf test is successful

# Nginx의 설정 파일이 바뀐 경우 아래 명령어를 입력해줘야 설정 파일이 반영된다.
$ sudo nginx -s reload

```

---

## 5️⃣ 실제로 로드 밸런싱이 되는지 확인하기

![image.png](attachment:45db7aba-2b0d-4b5e-97be-706bc13c8a82:image.png)

![image.png](attachment:b600c1cb-1bb8-41a6-8b0f-ac7bf659c900:image.png)

새로고침을 할 때마다 2개의 서버가 번갈아 응답하는 걸 확인할 수 있다.

![image.png](attachment:1669b62e-b630-4a0d-8347-c767fc1581a6:image.png)

### 브라우저 테스트

1. `https://api.jscode.p-e.kr` 접속
2. F5를 여러 번 눌러 새로고침
3. 응답하는 포트 번호가 바뀌는지 확인

---

---

---

### 터미널 테스트

```bash
# 10번 연속 요청 보내기
for i in {1..10}; do
    echo "Request $i:"
    curl -s <https://api.jscode.p-e.kr> | grep "port"
    echo "---"
done

```

### 로그로 확인

```bash
# 각 서버의 액세스 로그 실시간 확인
$ tail -f /var/log/nginx/access.log

```

---

## 🔄 로드 밸런싱 작동 원리

### Round Robin (기본값)

```
요청 1 → Server :8080
요청 2 → Server :8081
요청 3 → Server :8080
요청 4 → Server :8081
...

```

Nginx는 기본적으로 Round Robin 방식으로 요청을 분산합니다.

---

## 🔧 고급 설정 옵션

### 1. 가중치 설정

```
upstream backend {
    server localhost:8080 weight=3;  # 3배 더 많은 요청
    server localhost:8081 weight=1;  # 기본 요청량
}

```

### 2. 백업 서버 설정

```
upstream backend {
    server localhost:8080;
    server localhost:8081 backup;  # 8080이 다운될 때만 사용
}

```

### 3. 최대 실패 횟수 설정

```
upstream backend {
    server localhost:8080 max_fails=3 fail_timeout=30s;
    server localhost:8081 max_fails=3 fail_timeout=30s;
}

```

### 4. IP Hash 방식

```
upstream backend {
    ip_hash;  # 같은 클라이언트는 같은 서버로
    server localhost:8080;
    server localhost:8081;
}

```

---

## 📊 로드 밸런싱 확인 방법

### 서버별 요청 수 확인

```bash
# 8080 포트로 온 요청 수
$ grep "8080" /var/log/nginx/access.log | wc -l

# 8081 포트로 온 요청 수
$ grep "8081" /var/log/nginx/access.log | wc -l

```

### 실시간 모니터링

```bash
# 각 백엔드 서버의 연결 수 확인
$ watch -n 1 'netstat -an | grep -E "8080|8081" | grep ESTABLISHED | wc -l'

```

---

## 🛠️ 트러블슈팅

### 로드 밸런싱이 안 될 때

### 1️⃣ upstream 설정 확인

```bash
$ grep -A 5 "upstream" /etc/nginx/conf.d/websites/api.jscode.p-e.kr.conf

```

### 2️⃣ 백엔드 서버 상태 확인

```bash
$ ps aux | grep java
$ lsof -i:8080
$ lsof -i:8081

```

### 3️⃣ Nginx 에러 로그 확인

```bash
$ sudo tail -f /var/log/nginx/error.log

```

---

## 📋 최종 체크리스트

### 구현 완료

- [x]  Spring Boot 서버 2개 실행 (8080, 8081)
- [x]  Nginx upstream 설정 추가
- [x]  proxy_pass를 upstream으로 변경
- [x]  로드 밸런싱 동작 확인

### 달성 효과

- ✅ 트래픽 분산으로 서버 부하 감소
- ✅ 한 서버 장애 시에도 서비스 지속
- ✅ 수평적 확장 가능한 구조

> 🎉 성공! 이제 Nginx가 2개의 백엔드 서버로 트래픽을 자동으로 분산시킵니다!
>