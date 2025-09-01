# Blue-Green 무중단 배포 완전 가이드 (GitLab Runner + Jenkins)

## 시스템 아키텍처

### 전체 구성도

```
┌─────────────────────────────────────────────────────────────────┐
│                         EC2 Instance                           │
│                      (3.36.198.230)                           │
├─────────────────────────────────────────────────────────────────┤
│                        Host OS (Ubuntu)                        │
│                                                                 │
│  ┌───────────────┐  ┌─────────────────┐  ┌─────────────────┐    │
│  │    Nginx      │  │     Jenkins     │  │  GitLab Runner  │    │
│  │   :80, :443   │  │     :8080       │  │   (Docker)      │    │
│  └───────────────┘  └─────────────────┘  └─────────────────┘    │
│                                                                 │
│                     Docker Containers                          │
│  ┌─────────────────────────────────────────────────────────────┐ │
│  │              Blue-Green Application Stack                  │ │
│  │  ┌─────────────────┐  ┌─────────────────┐                  │ │
│  │  │ nginx-test-blue │  │ nginx-test-green│                  │ │
│  │  │  Port: 8081     │  │   Port: 8082    │                  │ │
│  │  │  (Active)       │  │   (Standby)     │                  │ │
│  │  └─────────────────┘  └─────────────────┘                  │ │
│  └─────────────────────────────────────────────────────────────┘ │
│  ┌─────────────────────────────────────────────────────────────┐ │
│  │              Monitoring Stack (Docker)                     │ │
│  │  ┌─────────────────┐  ┌─────────────────┐                  │ │
│  │  │   Prometheus    │  │    Grafana      │                  │ │
│  │  │ 127.0.0.1:9090  │  │     :3000       │                  │ │
│  │  │  (host network) │  │                 │                  │ │
│  │  └─────────────────┘  └─────────────────┘                  │ │
│  └─────────────────────────────────────────────────────────────┘ │
│                                                                 │
│              MySQL (EC2에 직접 설치)                            │
│                    :3306                                        │
└─────────────────────────────────────────────────────────────────┘

```

### CI/CD 파이프라인 흐름

```
Developer Push → GitLab
       │
       ├─→ GitLab Runner (빠른 빌드/테스트)
       │   ├─ MR 검증 (lint, format, test) : FE
       │   └─ 빌드 가능성 확인 : BE
       │
       └─→ Jenkins (main/develop 브랜치)
           ├─ CI Build → 공유 workspace
           ├─ Docker Build → 이미지 생성
           └─ Blue-Green Deploy → 무중단 배포

```

- GitLab Runner 실패 시 Jenkins 실행 방지가 필요하다면, Branch Protection Rules 사용:
    
    ```java
    Settings → Repository → Protected branches
    → Allowed to merge: Developers + Maintainers
    → Require successful pipeline: ✓
    ```
    

## 1. 기본 환경 준비

### 1.1 시스템 업데이트 및 디렉토리 구조

```bash
# 시스템 업데이트
sudo apt update && sudo apt upgrade -y

# 필수 패키지 설치
sudo apt install -y curl wget git vim net-tools software-properties-common unzip

# 타임존 설정
sudo timedatectl set-timezone Asia/Seoul

# 프로젝트 디렉토리 구조 생성
# mkdir -p ~/nginx-test-project/{infra/dev/{docker,nginx,monitoring,scripts},jenkins}

```

### 1.2 프로젝트 디렉토리 구조

```
nginx-test-project/
├── src/main/java/
├── src/main/resources/
│   └── application.yml
├── infra/dev/
│   ├── docker/
│   │   ├── docker-compose-blue.yaml
│   │   └── docker-compose-green.yaml
│   ├── nginx/
│   │   ├── nginx-blue.conf
│   │   └── nginx-green.conf
│   ├── monitoring/
│   │   ├── docker-compose.yml
│   │   └── prometheus.yml
│   ├── scripts/
│   │   └── deploy.sh
│   └── .env.example
├── jenkins/
│   ├── ci-pipeline-shared.groovy
│   ├── docker-build.groovy
│   └── blue-green-deploy.groovy
├── .gitlab-ci.yml
├── build.gradle
└── Dockerfile

```

## 2. Docker 환경 구성

### 2.1 Docker 및 Docker Compose 설치

```bash
# Docker GPG 키 추가
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /usr/share/keyrings/docker-archive-keyring.gpg

# Docker 저장소 추가
echo "deb [arch=$(dpkg --print-architecture) signed-by=/usr/share/keyrings/docker-archive-keyring.gpg] https://download.docker.com/linux/ubuntu $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# Docker 설치
sudo apt update
sudo apt install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# 사용자를 docker 그룹에 추가
sudo usermod -aG docker $USER
newgrp docker

# Docker 서비스 시작
sudo systemctl start docker
sudo systemctl enable docker

```

### 2.2 Docker Compose 파일 설정

### docker-compose-blue.yaml

```yaml
version: '3.8'

services:
  app-blue:
    image: nginx-test:latest
    container_name: nginx-test-blue
    ports:
      - "8081:8080"
    env_file:
      - ../.env
    extra_hosts:
      - "host.docker.internal:host-gateway"
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 10s
      timeout: 10s
      retries: 3
      start_period: 10s

```

### docker-compose-green.yaml

```yaml
version: '3.8'

services:
  app-green:
    image: nginx-test:latest
    container_name: nginx-test-green
    ports:
      - "8082:8080"
    env_file:
      - ../.env
    extra_hosts:
      - "host.docker.internal:host-gateway"
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 10s
      timeout: 10s
      retries: 3
      start_period: 10s

```

## 3. MySQL 데이터베이스 설치 (EC2 직접 설치)

### 3.1 MySQL 서버 설치

```bash
# MySQL 서버 설치
sudo apt update
sudo apt install -y mysql-server

# MySQL 보안 설정
sudo mysql_secure_installation
# - root 비밀번호 설정: yes
# - 익명 사용자 제거: yes
# - 원격 root 로그인 차단: yes (로컬 관리만 허용)
# - 테스트 데이터베이스 제거: yes
# - 권한 테이블 다시 로드: yes

```

### 3.2 MySQL 설정 변경

```bash
# MySQL 설정 파일 편집
sudo vim /etc/mysql/mysql.conf.d/mysqld.cnf

# 다음 설정 수정/추가:
bind-address = 0.0.0.0  # 외부 접속 허용 (필요시)
max_connections = 200
character-set-server = utf8mb4
collation-server = utf8mb4_unicode_ci

# 설정 문법 검사
sudo mysqld --validate-config

# MySQL 재시작
sudo systemctl restart mysql

```

### 3.3 데이터베이스 및 사용자 생성

```bash
# MySQL 접속
sudo mysql -u root -p

# 데이터베이스 생성
CREATE DATABASE `nginx-test` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 사용자 생성 및 권한 부여
CREATE USER 'ssafy'@'%' IDENTIFIED BY 'ssafy';
GRANT ALL PRIVILEGES ON `nginx-test`.* TO 'ssafy'@'%';

# 로컬 접속용 사용자도 생성 (더 안전)
CREATE USER 'ssafy'@'localhost' IDENTIFIED BY 'ssafy';
GRANT ALL PRIVILEGES ON `nginx-test`.* TO 'ssafy'@'localhost';

FLUSH PRIVILEGES;

# 확인
SHOW DATABASES;
SELECT User, Host FROM mysql.user WHERE User = 'ssafy';

EXIT;

```

### 3.4 MySQL 서비스 관리

```bash
# MySQL 서비스 상태 확인
sudo systemctl status mysql

# 부팅 시 자동 시작 설정
sudo systemctl enable mysql

# 접속 테스트
mysql -u ssafy -p -e "SHOW DATABASES;"

```

## 4. Java 및 Gradle 설치

### 4.1 Java 17 설치

```bash
# OpenJDK 17 설치
sudo apt install -y openjdk-21-jdk

# JAVA_HOME 설정
echo "export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64" >> ~/.bashrc
echo "export PATH=\$PATH:\$JAVA_HOME/bin" >> ~/.bashrc
source ~/.bashrc

# 확인
java -version

```

### 4.2 Gradle 설치

```bash
# Gradle 8.5 다운로드 및 설치
wget https://services.gradle.org/distributions/gradle-8.5-bin.zip
sudo unzip -d /opt/gradle gradle-8.5-bin.zip
echo "export PATH=\$PATH:/opt/gradle/gradle-8.5/bin" >> ~/.bashrc
source ~/.bashrc

# 정리
rm gradle-8.5-bin.zip

# 확인
gradle -v

```

## 5. GitLab Runner 설정

### 5.1 GitLab Runner 설치

```bash
# GitLab Runner 바이너리 다운로드
sudo curl -L --output /usr/local/bin/gitlab-runner https://gitlab-runner-downloads.s3.amazonaws.com/latest/binaries/gitlab-runner-linux-amd64
sudo chmod +x /usr/local/bin/gitlab-runner

# GitLab Runner 사용자 생성
sudo useradd --comment 'GitLab Runner' --create-home gitlab-runner --shell /bin/bash

# 설치 및 서비스 등록
sudo gitlab-runner install --user=gitlab-runner --working-directory=/home/gitlab-runner
sudo gitlab-runner start

# Docker 권한 부여
sudo usermod -aG docker gitlab-runner

# Runner 등록
sudo gitlab-runner register \
  --url https://lab.ssafy.com \
  --token glrt-fVEdMNg--AYEf-vR8uNk8286MQpwOmSxeHYKdDozCnU6anE1FA.01.1e0p2f8de
  
#sudo gitlab-runner register \
  --url https://lab.ssafy.com \
  --registration-token YOUR_TOKEN_HERE \
  --executor docker \
  --docker-image gradle:8.5-jdk21 \
  --description "nginx-test-runner" \
  --docker-volumes /var/run/docker.sock:/var/run/docker.sock \
  --tag-list "docker,nginx-test" \
  --run-untagged=false \
  --locked=false

```

![image.png](attachment:54a36c06-8414-4ab0-af91-e296efbadd77:image.png)

- gitlab runner 등록 파라미터
    1. url
        - `--url https://lab.ssafy.com`: GitLab 인스턴스의 주소 (repository URL 아님)
        - 전체 GitLab 서버 주소 의미
    2. Docker Volume
        
        ```bash
        --docker-volumes /var/run/docker.sock:/var/run/docker.sock
        ```
        
        - 의미
            - Docker 소켓을 Runner 컨테이너 내부에 마운트
        - 용도
            - Runner가 Docker 명령어를 실행할 수 있게 함 (Docker-in-Docker)
        - 예시
            - 빌드 중 Docker 이미지를 만들거나 다른 컨테이너를 실행해야 할 때
    3. run-untagged
        
        ```bash
        --run-untagged=false
        ```
        
        - 의미
            - `false` : 태그가 지정된 job만 실행
            - `true` : 태그 없는 job도 실행
            - `.gitlab-ci.yml` : 에서 `tag:` 지정도 안된 job의 실행 여부 결정
    4. locked
        
        ```bash
        --locked=false
        ```
        
        - 의미
            - `false`: 다른 프로젝트에서도 이 Runner를 사용 가능 (=Shared Runner)
            - `true`: 현재 프로젝트에서만 사용 (Project specific Runner
        - 일반적인 설정
            - 특정 프로젝트 전용: `--locked=true`
            - 태그 없는 job도 실행 : `--run-untagged=true`

![image.png](attachment:363e1cb9-b7f2-4600-9a85-1b9b10b9de89:image.png)

- gitlab runner Registration Token 얻기
    - 프로젝트 레벨 Runner
        
        ![image.png](attachment:795da166-6696-46ff-8150-8e582069c3db:image.png)
        
        ![image.png](attachment:e7f40a2c-3fe8-49bb-ab9f-9722de1b54aa:image.png)
        
        ![image.png](attachment:86b75c6b-790c-4f8b-85e8-644e9b9eb7fe:image.png)
        
        1. GitLab 프로젝트 페이지 → Settings → CI/CD
        2. Runners 섹션 확장
        3. "New project runner" 버튼 클릭
        4. 태그 설정 후 "Create runner"
        5. 나타나는 registration token 복사
    - Group 레벨 Runner
        - Group 페이지 → Settings → CI/CD → Runners
- gitlab 사이트 version 확인
    
    ![image.png](attachment:80bad0ae-9dd0-4702-a809-3d306bec050e:image.png)
    

### 5.2 .gitlab-ci.yml 설정 (선택사항)

**Option 1: GitLab Webhook만 사용하는 경우 (권장)**

- `.gitlab-ci.yml` 파일 불필요
- GitLab → Webhook → Jenkins로 모든 CI/CD 처리
- 섹션 5 전체를 건너뛰고 Jenkins 설정으로 이동

✅ **Option 2: MR 테스트용 GitLab Runner 사용**

```yaml
stages:
  - test

variables:
  GRADLE_OPTS: "-Dorg.gradle.daemon=false"

test:
  stage: test
  image: gradle:8.5-jdk21
  tags:
    - docker  # Runner에 설정된 태그 추가
  script:
    - chmod +x ./gradlew
    - ./gradlew test
  rules:
    - if: $CI_PIPELINE_SOURCE == "merge_request_event"
    - if: $CI_COMMIT_BRANCH == "master"
    - if: $CI_COMMIT_BRANCH == "develop"
```

**Option 3: 전체 GitLab CI/CD 사용 (Jenkins 대체)**

```yaml
stages:
  - build
  - deploy

build:
  stage: build
  image: gradle:8.5-jdk21
  script:
    - chmod +x ./gradlew
    - ./gradlew clean build
  artifacts:
    paths:
      - build/libs/*.jar
    expire_in: 1 week
  rules:
    - if: $CI_COMMIT_BRANCH == "main"
    - if: $CI_COMMIT_BRANCH == "develop"

deploy:
  stage: deploy
  image: docker:latest
  services:
    - docker:dind
  script:
    - docker build -t nginx-test:latest .
    - # 배포 스크립트 실행
  rules:
    - if: $CI_COMMIT_BRANCH == "main"

```

## 6. Jenkins 설정

### 6.1 Jenkins 설치

```bash
# Jenkins GPG 키 추가
curl -fsSL https://pkg.jenkins.io/debian-stable/jenkins.io-2023.key | sudo tee /usr/share/keyrings/jenkins-keyring.asc > /dev/null

# Jenkins 저장소 추가
echo deb [signed-by=/usr/share/keyrings/jenkins-keyring.asc] https://pkg.jenkins.io/debian-stable binary/ | sudo tee /etc/apt/sources.list.d/jenkins.list > /dev/null

# Jenkins 설치
sudo apt update
sudo apt install -y jenkins

# Jenkins를 docker 그룹에 추가
sudo usermod -aG docker jenkins

# Jenkins 시작
sudo systemctl daemon-reload
sudo systemctl start jenkins
sudo systemctl enable jenkins

# 초기 비밀번호 확인
sudo cat /var/lib/jenkins/secrets/initialAdminPassword

```

### 6.2 Jenkins 초기 설정

1. 브라우저에서 `http://3.36.198.230:8080` 접속
2. 초기 비밀번호 입력
3. Install suggested plugins 선택
    
    ![image.png](attachment:846a624d-8b7c-4a65-90ba-edf9cf3c4289:image.png)
    
    ![image.png](attachment:be948401-7b5b-4b77-82ca-5dd15c9a7695:image.png)
    
4. 관리자 계정 생성
    
    ![image.png](attachment:fb2faefe-70fe-40b0-8b45-5b5a1050143b:image.png)
    
5. Jenkins URL 설정: `https://jenkins.nginx-test.store/`
    
    ![image.png](attachment:45491578-8a37-4b95-bec9-dabe55af7233:image.png)
    

### 6.3 필수 플러그인 설치

- 설치 절차
    
    ![image.png](attachment:5e8c6a58-f48c-4070-9b49-9acd42c55891:image.png)
    
    ![image.png](attachment:56963ece-1d67-48ce-97b0-c4faaeebc680:image.png)
    
    ![image.png](attachment:30b7fabf-5755-497b-aa50-096e2d3c3536:image.png)
    
    - 필수 플러그인 종류
        1. Pipeline
            - **Pipeline Utility Steps**
        2. GitLab Plugin
            - GitLab
        3. Docker Pipeline
        4. Credentials Binding

### 6.2 공유 작업공간 생성

```bash
sudo mkdir -p /tmp/shared-workspace
sudo chown jenkins:jenkins /tmp/shared-workspace
sudo chmod 755 /tmp/shared-workspace

```

### 6.3 Jenkins Credentials 설정

1. Jenkins 관리 → Credentials → System → Global credentials → Add Credentials
    
    ![image.png](attachment:7fbe8352-f7b8-406f-8b09-2808406182f5:image.png)
    
    ![image.png](attachment:f2442600-3649-46f0-bc66-260b55c29c8d:image.png)
    
    ![image.png](attachment:c00053da-fd9d-47b1-adfe-6183035746a3:image.png)
    
    ![image.png](attachment:aae5a369-e3a1-4183-aa0a-36f578cb10fa:image.png)
    
2. GitLab 인증 정보 추가:
    - Kind: Username with password
    - ID: `gitlab_username_with_pw`
    - Username: GitLab 사용자명
    - Password: GitLab Personal Access Token
        - access token 확인 위치
            
            ![image.png](attachment:c23a9b27-bd8a-4ed5-956f-ddfc070ca5ab:image.png)
            
            ![image.png](attachment:b0abae34-830e-4ff2-842c-1df1d4469a53:image.png)
            
            - GitLab Personal Access Token은 GitLab에서 생성해야 합니다:
                - GitLab → User Settings → Access Tokens
                - Scope: `api`, `read_repository`, `write_repository` 체크
                    
                    ![screencapture-lab-ssafy-user-settings-personal-access-tokens-2025-08-26-15_06_22.png](attachment:cce5de13-c004-4c5e-82c1-ef17d8da276d:screencapture-lab-ssafy-user-settings-personal-access-tokens-2025-08-26-15_06_22.png)
                    
                - 생성된 토큰을 복사하여 Password 필드에 입력
                    
                    ![image.png](attachment:b4e56e53-dca6-42b4-b837-42c104cd128a:image.png)
                    
3. 환경 변수 파일 추가:
    
    ![image.png](attachment:789343d7-ccc2-40ac-a19d-9fb7d4652beb:image.png)
    
    - Kind: Secret file
    - ID: `dev-env-file`
    - File: .env 파일 업로드

### 6.4 Jenkins Pipeline Scripts

### jenkins/ci-pipeline-shared.groovy

```groovy
pipeline {
    agent any

    parameters {
        string(name: 'BRANCH_NAME', defaultValue: 'master', description: '빌드할 브랜치')
        string(name: 'SHARED_WORKSPACE', defaultValue: '/tmp/shared-workspace', description: '공유 작업 공간 디렉토리')
        string(name: 'SERVICE_NAME', defaultValue: 'nginx-test', description: '서비스 이름')
    }

    environment {
        SHARED_DIR = "${params.SHARED_WORKSPACE}/${params.SERVICE_NAME}"
        JAVA_HOME = '/usr/lib/jvm/java-21-openjdk-amd64'
        PATH = "${JAVA_HOME}/bin:${PATH}"
    }

    stages {
        stage('Build') {
            steps {
                echo "🔨 Building Spring Boot application"
                sh '''
                    chmod +x ./gradlew
                    ./gradlew clean build --refresh-dependencies --no-build-cache --rerun-tasks
                '''
            }
        }

        stage('Copy to Shared Directory') {
            steps {
                echo "📤 Copying build artifacts to shared directory"
                sh '''
                    mkdir -p ${SHARED_DIR}
                    rm -rf ${SHARED_DIR}/*
                    cp -r build/libs ${SHARED_DIR}/

                    cat > ${SHARED_DIR}/build-info.txt << EOF
BUILD_DATE=$(date)
BRANCH_NAME=${BRANCH_NAME}
BUILD_NUMBER=${BUILD_NUMBER}
GIT_COMMIT=${GIT_COMMIT}
EOF
                '''
            }
        }

        stage('Test Results') {
            steps {
                script {
                    def testResults = findFiles(glob: 'build/test-results/test/*.xml')
                    if (testResults.length > 0) {
                        junit 'build/test-results/test/*.xml'
                    } else {
                        echo "⚠️ No test results found - skipping test report"
                    }
                }
            }
        }
    }

    post {
        success {
            echo "🎉 CI Build completed successfully!"
            build job: 'nginx-test-docker-build', wait: false
        }
        failure {
            echo "❌ CI Build failed!"
        }
        always {
            cleanWs()
        }
    }
}

```

### jenkins/docker-build.groovy

```groovy
pipeline {
    agent any

    parameters {
        string(name: 'SERVICE_NAME', defaultValue: 'nginx-test', description: '빌드할 서비스 이름')
        string(name: 'SHARED_WORKSPACE', defaultValue: '/tmp/shared-workspace', description: '공유 작업 공간 디렉토리')
    }

    environment {
        IMAGE_NAME = "${params.SERVICE_NAME}:latest"
        SHARED_DIR = "${params.SHARED_WORKSPACE}/${params.SERVICE_NAME}"
    }

    stages {
        stage('Copy Artifacts from Shared Directory') {
            steps {
                sh '''
                    if [ ! -d "${SHARED_DIR}/libs" ]; then
                        echo "❌ No libs directory found in shared workspace"
                        exit 1
                    fi

                    mkdir -p build/libs
                    cp ${SHARED_DIR}/libs/*.jar build/libs/
                    echo "✅ JAR files copied to workspace"
                '''
            }
        }

        stage('Build Docker Image') {
            steps {
                script {
                    sh '''
                        # 이전 이미지 백업
                        docker tag ${IMAGE_NAME} ${IMAGE_NAME}-previous || true

                        # 새 이미지 빌드
                        docker build -t ${IMAGE_NAME} .
                        echo "✅ Docker image built successfully: ${IMAGE_NAME}"

                        # 이미지 확인
                        docker images | grep ${SERVICE_NAME}
                    '''
                }
            }
        }
    }

    post {
        success {
            echo "🎉 Docker build completed successfully!"
            build job: 'nginx-test-deploy', wait: false
        }
        failure {
            echo "❌ Docker build failed!"
        }
    }
}

```

### jenkins/blue-green-deploy.groovy

```groovy
pipeline {
    agent any

    parameters {
        string(name: 'SERVICE_NAME', defaultValue: 'nginx-test', description: '배포할 서비스 이름')
    }

    environment {
        IMAGE_NAME = "${params.SERVICE_NAME}:latest"
    }

    stages {
        stage('Prepare Environment') {
            steps {
                dir('infra/dev') {
                    withCredentials([file(credentialsId: 'dev-env-file', variable: 'ENV_FILE')]) {
                        sh '''
                            cp "${ENV_FILE}" .env
                            chmod 600 .env
                            echo "✅ Environment file prepared"
                        '''
                    }
                }
            }
        }

        stage('Blue-Green Deploy') {
            steps {
                dir('infra/dev') {
                    sh '''
                        chmod +x scripts/deploy.sh
                        scripts/deploy.sh
                    '''
                }
            }
        }

        stage('Health Check') {
            steps {
                sh '''
                    echo "🔍 Final deployment status:"
                    docker ps --format "table {{.Names}}\\t{{.Status}}\\t{{.Ports}}" | grep nginx-test

                    # 활성 포트 확인
                    ACTIVE_PORT=$(grep "server localhost:" /etc/nginx/sites-enabled/nginx-test | awk -F: '{print $2}' | tr -d ';')
                    echo "✅ Active port: $ACTIVE_PORT"

                    # 헬스 체크
                    curl -f http://localhost:${ACTIVE_PORT}/actuator/health || exit 1
                '''
            }
        }
    }

    post {
        success {
            echo "🎉 Deployment completed successfully!"
        }
        failure {
            echo "❌ Deployment failed!"
        }
        always {
            sh 'rm -f infra/dev/.env || true'
        }
    }
}

```

## 7. Nginx 설정

### 7.1 Nginx 설치 및 기본 설정

```bash
# Nginx 설치
sudo apt install -y nginx

# 기본 사이트 비활성화
sudo rm -f /etc/nginx/sites-enabled/default

# Nginx 시작
sudo systemctl start nginx
sudo systemctl enable nginx

```

### 7.2 Nginx 설정 파일

### nginx/nginx-blue.conf

```
upstream backend {
    server localhost:8081;
    keepalive 32;
}

server {
    listen 80;
    server_name api.nginx-test.store;

    access_log /var/log/nginx/nginx-test.access.log;
    error_log /var/log/nginx/nginx-test.error.log;

    location / {
        proxy_pass http://backend;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_set_header Connection "";

        proxy_connect_timeout 5s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
        proxy_buffering on;
        proxy_buffer_size 4k;
        proxy_buffers 8 4k;
    }
}

server {
    listen 127.0.0.1:18080;
    server_name localhost;

    location = /actuator/prometheus {
        proxy_pass http://backend;
        proxy_http_version 1.1;
        proxy_set_header Connection "";
        proxy_buffering off;
    }
}

server {
    listen 80;
    server_name jenkins.nginx-test.store;

    location / {
        proxy_pass http://localhost:8080;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_set_header X-Forwarded-Port 443;
        proxy_request_buffering off;
    }
}

server {
    listen 80;
    server_name grafana.nginx-test.store;

    location / {
        proxy_pass http://localhost:3000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}

```

### nginx/nginx-green.conf

```
upstream backend {
    server localhost:8082;
    keepalive 32;
}

# 나머지 설정은 blue와 동일

```

### 7.3 배포 스크립트

### scripts/deploy.sh

```bash
#!/bin/bash

set -e

echo "🚀 BLUE/GREEN 배포 시작"
echo "⏰ 시작 시간: $(date '+%Y-%m-%d %H:%M:%S')"

# nginx 설정 파일 경로
NGINX_SITES_AVAILABLE="/etc/nginx/sites-available"
NGINX_SITES_ENABLED="/etc/nginx/sites-enabled"
NGINX_SITE_NAME="nginx-test"

# 디버그 모드 설정 (실패 시 컨테이너 유지)
DEBUG_MODE="${DEBUG_MODE:-false}"

# 현재 활성 환경 확인
CURRENT_ENV=""
BLUE_RUNNING=false
GREEN_RUNNING=false

if docker ps --format "table {{.Names}}" | grep -q "nginx-test-blue"; then
    BLUE_RUNNING=true
fi

if docker ps --format "table {{.Names}}" | grep -q "nginx-test-green"; then
    GREEN_RUNNING=true
fi

# 환경 상태에 따른 처리
if [ "$BLUE_RUNNING" = true ] && [ "$GREEN_RUNNING" = true ]; then
    echo "⚠️ 두 환경 모두 실행 중입니다. green 환경을 중지합니다..."
    docker-compose -p nginx-green -f docker/docker-compose-green.yaml down
    CURRENT_ENV="blue"
elif [ "$BLUE_RUNNING" = true ]; then
    CURRENT_ENV="blue"
elif [ "$GREEN_RUNNING" = true ]; then
    CURRENT_ENV="green"
fi

# 새로운 환경 결정
if [ "$CURRENT_ENV" = "blue" ]; then
    NEW_ENV="green"
    NEW_PORT="8082"
    OLD_ENV="blue"
    OLD_PORT="8081"
else
    NEW_ENV="blue"
    NEW_PORT="8081"
    OLD_ENV="green"
    OLD_PORT="8082"
fi

echo "📋 현재: ${CURRENT_ENV:-없음} → 배포 대상: $NEW_ENV (포트 $NEW_PORT)"

# 시스템 리소스 확인
echo "📊 시스템 리소스 상태:"
free -h
echo ""
docker system df
echo ""

# 새로운 환경 시작 - 프로젝트 이름 지정
echo "🎯 $NEW_ENV 환경 시작 중..."
docker-compose -p nginx-${NEW_ENV} -f docker/docker-compose-${NEW_ENV}.yaml up -d

# 컨테이너 시작 대기
echo "⏳ 컨테이너 시작 대기중..."
sleep 10

# 컨테이너 상태 확인
echo "🔍 컨테이너 상태 확인:"
docker ps -a | grep nginx-test-${NEW_ENV}
echo ""

# Health check
echo "🏥 헬스 체크 시작..."
MAX_ATTEMPTS=40
ATTEMPT=0
RESTART_COUNT=0
SUCCESS=false

while [ $ATTEMPT -lt $MAX_ATTEMPTS ]; do
    ATTEMPT=$((ATTEMPT + 1))

    # Container status check
    CONTAINER_STATUS=$(docker inspect --format='{{.State.Status}}' nginx-test-${NEW_ENV} 2>/dev/null || echo "unknown")
    CONTAINER_RESTART_COUNT=$(docker inspect --format='{{.RestartCount}}' nginx-test-${NEW_ENV} 2>/dev/null || echo "0")

    # 재시작 감지
    if [ "$CONTAINER_RESTART_COUNT" -gt "$RESTART_COUNT" ]; then
        echo "⚠️ 컨테이너가 재시작되었습니다! (재시작 횟수: $CONTAINER_RESTART_COUNT)"
        RESTART_COUNT=$CONTAINER_RESTART_COUNT
        echo "🔍 재시작 후 로그 (최근 30줄):"
        docker logs nginx-test-${NEW_ENV} --tail 30 2>&1
        echo ""
    fi

    if [ "$CONTAINER_STATUS" != "running" ]; then
        echo "⏳ 컨테이너 시작 대기 중... (시도 $ATTEMPT/$MAX_ATTEMPTS, 상태: $CONTAINER_STATUS)"

        # 컨테이너가 종료된 경우 종료 코드 확인
        if [ "$CONTAINER_STATUS" = "exited" ]; then
            EXIT_CODE=$(docker inspect --format='{{.State.ExitCode}}' nginx-test-${NEW_ENV} 2>/dev/null || echo "unknown")
            echo "❌ 컨테이너가 종료됨. 종료 코드: $EXIT_CODE"
        fi

        sleep 5
        continue
    fi

    # Health check
    HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:${NEW_PORT}/health-check 2>/dev/null || echo "000")

    if [ "$HTTP_CODE" = "200" ]; then
        echo "✅ $NEW_ENV 환경이 정상 상태입니다!"
        SUCCESS=true

        # 추가 확인
        echo "🔍 엔드포인트 확인:"
        curl -s http://localhost:${NEW_PORT}/ | jq . 2>/dev/null || echo "메인 엔드포인트 응답 실패"
        echo ""
        curl -s http://localhost:${NEW_PORT}/health-check | jq . 2>/dev/null || echo "헬스체크 응답 실패"

        break
    fi

    echo "⏳ 헬스 체크 대기 중... (시도 $ATTEMPT/$MAX_ATTEMPTS, HTTP 상태: $HTTP_CODE)"

    if [ $((ATTEMPT % 5)) -eq 0 ]; then
        echo "📋 진행 상황: $ATTEMPT/$MAX_ATTEMPTS 시도 완료"
        echo "🔍 컨테이너 로그 (최근 20줄):"
        docker logs nginx-test-${NEW_ENV} --tail 20 2>&1
        echo ""

        # 프로세스 확인
        echo "🔍 Java 프로세스 확인:"
        docker exec nginx-test-${NEW_ENV} ps aux 2>/dev/null | grep java || echo "Java 프로세스를 찾을 수 없음"
        echo ""

        # 메모리 사용량 확인
        echo "🔍 컨테이너 리소스 사용량:"
        docker stats nginx-test-${NEW_ENV} --no-stream || echo "리소스 확인 실패"
        echo ""
    fi

    sleep 5
done

if [ "$SUCCESS" = false ]; then
    echo "❌ 헬스 체크 실패!"
    echo ""
    echo "========================================="
    echo "📋 디버깅을 위한 상세 정보"
    echo "========================================="

    # 전체 로그
    echo "📋 전체 애플리케이션 로그:"
    echo "========================================="
    docker logs nginx-test-${NEW_ENV} 2>&1
    echo "========================================="
    echo ""

    # 컨테이너 상세 정보
    echo "🔍 컨테이너 상세 정보:"
    echo "========================================="
    docker inspect nginx-test-${NEW_ENV} | jq '{
        State: .State,
        Config: {
            Env: .Config.Env,
            Cmd: .Config.Cmd,
            Entrypoint: .Config.Entrypoint
        },
        HostConfig: {
            Memory: .HostConfig.Memory,
            CpuShares: .HostConfig.CpuShares,
            RestartPolicy: .HostConfig.RestartPolicy
        }
    }' 2>/dev/null || docker inspect nginx-test-${NEW_ENV}
    echo "========================================="
    echo ""

    # 환경 변수 확인
    echo "🔍 컨테이너 환경 변수:"
    echo "========================================="
    docker exec nginx-test-${NEW_ENV} printenv 2>/dev/null | sort || echo "환경 변수 확인 실패"
    echo "========================================="
    echo ""

    # 디스크 사용량
    echo "🔍 컨테이너 내부 디스크 사용량:"
    echo "========================================="
    docker exec nginx-test-${NEW_ENV} df -h 2>/dev/null || echo "디스크 사용량 확인 실패"
    echo "========================================="
    echo ""

    # 네트워크 연결 확인
    echo "🔍 네트워크 연결 상태:"
    echo "========================================="
    docker exec nginx-test-${NEW_ENV} netstat -tuln 2>/dev/null || echo "네트워크 상태 확인 실패"
    echo "========================================="
    echo ""

    # 최근 이벤트
    echo "🔍 Docker 이벤트 (최근 10분):"
    echo "========================================="
    docker events --since 10m --until now --filter container=nginx-test-${NEW_ENV} || echo "이벤트 확인 실패"
    echo "========================================="
    echo ""

    # 디버그 모드에서는 컨테이너를 제거하지 않음
    if [ "$DEBUG_MODE" = "true" ]; then
        echo "⚠️ 디버그 모드: 컨테이너를 유지합니다."
        echo "📌 실패한 컨테이너 확인 방법:"
        echo "   - 로그 확인: docker logs nginx-test-${NEW_ENV}"
        echo "   - 컨테이너 접속: docker exec -it nginx-test-${NEW_ENV} bash"
        echo "   - 컨테이너 상태: docker inspect nginx-test-${NEW_ENV}"
        echo "   - 컨테이너 제거: docker-compose -p nginx-${NEW_ENV} -f docker/docker-compose-${NEW_ENV}.yaml down"
    else
        echo "🔄 컨테이너를 제거합니다..."
        docker-compose -p nginx-${NEW_ENV} -f docker/docker-compose-${NEW_ENV}.yaml down
    fi

    exit 1
fi

# nginx 설정 업데이트
echo "🔧 nginx 설정 업데이트 중..."
if [ -f "$(pwd)/nginx/nginx-${NEW_ENV}.conf" ]; then
    sudo cp $(pwd)/nginx/nginx-${NEW_ENV}.conf ${NGINX_SITES_AVAILABLE}/${NGINX_SITE_NAME}
    sudo ln -sf ${NGINX_SITES_AVAILABLE}/${NGINX_SITE_NAME} ${NGINX_SITES_ENABLED}/${NGINX_SITE_NAME}

    if sudo nginx -t; then
        sudo systemctl reload nginx
        echo "✅ nginx 재로드 완료"
    else
        echo "❌ nginx 설정 테스트 실패"
        # 롤백
        if [ "$CURRENT_ENV" != "" ]; then
            sudo cp $(pwd)/nginx/nginx-${OLD_ENV}.conf ${NGINX_SITES_AVAILABLE}/${NGINX_SITE_NAME}
            sudo ln -sf ${NGINX_SITES_AVAILABLE}/${NGINX_SITE_NAME} ${NGINX_SITES_ENABLED}/${NGINX_SITE_NAME}
            sudo systemctl reload nginx
        fi

        # 디버그 모드에서는 컨테이너를 유지
        if [ "$DEBUG_MODE" != "true" ]; then
            docker-compose -p nginx-${NEW_ENV} -f docker/docker-compose-${NEW_ENV}.yaml down
        fi
        exit 1
    fi
else
    echo "⚠️ nginx 설정 파일이 없습니다. 스킵합니다."
fi

# 최종 확인
echo "🔍 새 환경 최종 확인..."
FINAL_CHECK=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:${NEW_PORT}/health-check)
if [ "$FINAL_CHECK" != "200" ]; then
    echo "❌ 최종 확인 실패!"
    exit 1
fi

# 기존 환경 종료 - 프로젝트 이름 지정하여 orphan 제거
if [ "$CURRENT_ENV" != "" ]; then
    echo "🛑 기존 $OLD_ENV 환경 중지 중..."
    sleep 10  # 트래픽 전환을 위한 대기
    docker-compose -p nginx-${OLD_ENV} -f docker/docker-compose-${OLD_ENV}.yaml down --remove-orphans || true
fi

echo ""
echo "🎉 배포가 성공적으로 완료되었습니다!"
echo "   이전: ${CURRENT_ENV:-없음} → 신규: $NEW_ENV (포트 $NEW_PORT)"
echo "   완료 시간: $(date '+%Y-%m-%d %H:%M:%S')"

# Final verification
echo ""
echo "📊 최종 상태:"
docker ps --filter "name=nginx-test" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

# 헬스 체크 엔드포인트 응답 확인
echo ""
echo "🏥 헬스 체크 응답:"
curl -s http://localhost:${NEW_PORT}/health-check | jq . 2>/dev/null || echo "JSON 파싱 실패"

# 성공적으로 종료
exit 0
```

## 8. Spring Boot 설정

### 8.1 application.yml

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
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true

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
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000

  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        format_sql: false
    show-sql: false

logging:
  level:
    root: INFO
    com.example: DEBUG

```

### 8.2 build.gradle

```
plugins {
    id 'java'
    id 'org.springframework.boot' version '3.0.12'
    id 'io.spring.dependency-management' version '1.1.0'
}

group = 'com.example'
version = '0.0.1-SNAPSHOT'

java {
    sourceCompatibility = '21'
}

configurations {
    compileOnly {
        extendsFrom annotationProcessor
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-actuator'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'io.micrometer:micrometer-registry-prometheus'

    runtimeOnly 'com.mysql:mysql-connector-j'

    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'

    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}

tasks.named('test') {
    useJUnitPlatform()
}

jar {
    enabled = false
}

```

### 8.3 Dockerfile

```docker
FROM openjdk:21-jdk-slim

# 타임존 설정
ENV TZ=Asia/Seoul
RUN apt-get update && \
    apt-get install -y tzdata curl && \
    ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && \
    echo $TZ > /etc/timezone && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# 애플리케이션 사용자 생성
RUN groupadd -r spring && useradd -r -g spring spring

WORKDIR /app

# JAR 파일 복사
COPY --chown=spring:spring build/libs/*.jar app.jar

# 포트 노출
EXPOSE 8080

# 사용자 전환
USER spring

# 헬스체크
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/health-check || exit 1

# 애플리케이션 실행
ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar app.jar"]

```

## 9. Prometheus & Grafana 모니터링 시스템

### 9.1 개요 및 아키텍처

```
┌─────────────────────────────────────────────────────────────┐
│                    모니터링 데이터 흐름                        │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  Spring Boot App  →  /actuator/prometheus  →  Nginx:18080  │
│       ↓                                           ↓         │
│  Metrics 생성                                Prometheus     │
│  (JVM, HTTP, DB)                            (수집/저장)     │
│                                                   ↓         │
│                                              Grafana       │
│                                            (시각화/알람)     │
└─────────────────────────────────────────────────────────────┘

```

### 9.2 Prometheus란?

- *시계열 데이터베이스(TSDB)**로 애플리케이션의 메트릭을 주기적으로 수집하고 저장합니다.

### 주요 특징

- Pull 방식: Prometheus가 타겟을 주기적으로 방문하여 데이터 수집
- 다차원 데이터 모델: 메트릭명과 key-value 레이블로 구성
- PromQL: 강력한 쿼리 언어 제공
- 자체 저장소: 로컬 디스크에 시계열 데이터 저장

### 수집하는 메트릭 예시

```
# JVM 메모리
jvm_memory_used_bytes{area="heap",id="G1 Eden Space"} 2.4576E7
jvm_memory_max_bytes{area="heap",id="G1 Eden Space"} 5.5574528E8

# HTTP 요청
http_server_requests_seconds_count{method="GET",status="200",uri="/api/users"} 142
http_server_requests_seconds_sum{method="GET",status="200",uri="/api/users"} 12.5

# 데이터베이스 연결
hikaricp_connections_active{pool="HikariPool-1"} 3
hikaricp_connections_idle{pool="HikariPool-1"} 7

```

### 9.3 Grafana란?

**메트릭 시각화 도구**로 Prometheus의 데이터를 대시보드로 표현합니다.

### 주요 기능

- 다양한 차트 타입: 선 그래프, 막대 그래프, 게이지, 히트맵 등
- 템플릿 변수: 동적 대시보드 생성
- 알람: 임계치 설정 및 알림 발송
- 대시보드 공유: JSON 형태로 import/export

### 9.4 모니터링 스택 설치

### monitoring/docker-compose.yml

```yaml
version: '3.8'

services:
  prometheus:
    image: prom/prometheus:latest
    container_name: prometheus
    network_mode: host  # 로컬호스트 접근을 위해
    volumes:
      - ./prometheus.yml:/etc/prometheus/prometheus.yml
      - prometheus_data:/prometheus
    command:
      - '--config.file=/etc/prometheus/prometheus.yml'
      - '--storage.tsdb.path=/prometheus'
      - '--storage.tsdb.retention.time=30d'  # 30일간 데이터 보관
      - '--web.enable-lifecycle'  # 설정 리로드 API 활성화
    restart: unless-stopped

  grafana:
    image: grafana/grafana:latest
    container_name: grafana
    ports:
      - "3000:3000"
    environment:
      - GF_SECURITY_ADMIN_USER=admin
      - GF_SECURITY_ADMIN_PASSWORD=admin123
      - GF_SERVER_ROOT_URL=https://grafana.nginx-test.store
      - GF_USERS_ALLOW_SIGN_UP=false
    volumes:
      - grafana_data:/var/lib/grafana
      - ./provisioning:/etc/grafana/provisioning  # 자동 프로비저닝
    restart: unless-stopped

volumes:
  prometheus_data:
    driver: local
  grafana_data:
    driver: local

```

### monitoring/prometheus.yml

```yaml
global:
  scrape_interval: 10s        # 메트릭 수집 주기
  evaluation_interval: 10s    # 규칙 평가 주기
  external_labels:
    monitor: 'nginx-test-monitor'
    environment: 'production'

# 알람 매니저 설정 (선택사항)
alerting:
  alertmanagers:
    - static_configs:
        - targets: []

# 수집 대상 설정
scrape_configs:
  # Spring Boot 애플리케이션 메트릭
  - job_name: 'nginx-test-app'
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ['127.0.0.1:18080']  # Nginx 프록시를 통해 접근
        labels:
          app: 'nginx-test'
          env: 'production'
          instance: 'blue-green'

    # 메트릭 필터링 (선택사항)
    metric_relabel_configs:
      # 불필요한 메트릭 제거
      - source_labels: [__name__]
        regex: 'jvm_gc_.*'
        action: drop

  # Prometheus 자체 메트릭
  - job_name: 'prometheus'
    static_configs:
      - targets: ['localhost:9090']

  # Docker 컨테이너 메트릭 (선택사항)
  - job_name: 'docker'
    static_configs:
      - targets: ['localhost:9323']  # cAdvisor
      

```

```yaml
# 구버전
global:
  scrape_interval: 10s
  evaluation_interval: 10s

scrape_configs:
  - job_name: 'nginx-test-app'
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ['127.0.0.1:18080']
        labels:
          app: 'nginx-test'
          env: 'production'

  - job_name: 'prometheus'
    static_configs:
      - targets: ['localhost:9090']
```

### 9.5 Spring Boot 설정

### application.yml 추가 설정

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
      base-path: /actuator
  metrics:
    export:
      prometheus:
        enabled: true
        # descriptions: true  # 메트릭 설명 포함
    tags:
      application: ${spring.application.name}
      environment: ${spring.profiles.active}
    distribution:
      percentiles-histogram:
        http.server.requests: true  # 히스토그램 활성화
      slo:
        http.server.requests: 50ms, 100ms, 200ms, 500ms  # SLO 설정

```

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
       include: health,info,metrics,prometheus
     base-path: /actuator
 metrics:
   export:
     prometheus:
       enabled: true
   tags:
     application: ${spring.application.name}
     environment: ${spring.profiles.active}
   distribution:
     percentiles-histogram:
       "[http.server.requests]": true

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
     maximum-pool-size: 10
     minimum-idle: 5
     connection-timeout: 30000

 jpa:
   hibernate:
     ddl-auto: update
   properties:
     hibernate:
       dialect: org.hibernate.dialect.MySQL8Dialect
       format_sql: false
   show-sql: false

logging:
 level:
   root: INFO
   com.example: DEBUG
```

### 9.6 유용한 PromQL 쿼리

```
# 1. 애플리케이션 상태
up{job="nginx-test-app"}

# 2. JVM 메모리 사용률 (%)
(jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"}) * 100

# 3. HTTP 요청 처리 속도 (req/sec)
rate(http_server_requests_seconds_count[5m])

# 4. HTTP 에러율 (%)
sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
/
sum(rate(http_server_requests_seconds_count[5m])) * 100

# 5. 평균 응답시간 (P95)
histogram_quantile(0.95,
  rate(http_server_requests_seconds_bucket[5m])
)

# 6. DB 커넥션 풀 사용률
hikaricp_connections_active / hikaricp_connections_max * 100

# 7. Blue/Green 배포 중 메트릭 비교
jvm_memory_used_bytes{container_name="nginx-test-blue"}
and
jvm_memory_used_bytes{container_name="nginx-test-green"}

```

### 9.7 Grafana 대시보드 설정

### 1. 데이터소스 추가

```bash
# API를 통한 자동 추가
curl -X POST -H "Content-Type: application/json" \\
  -d '{
    "name":"Prometheus",
    "type":"prometheus",
    "url":"<http://localhost:9090>",
    "access":"proxy",
    "isDefault":true
  }' \\
  <http://admin:admin123@localhost:3000/api/datasources>

```

### 2. 추천 대시보드 Import

- **JVM (Micrometer)**: ID 4701
- **Spring Boot Statistics**: ID 6756
- **Node Exporter**: ID 1860
- **Docker Container**: ID 193

### 3. 커스텀 대시보드 예시

```json
{
  "dashboard": {
    "title": "Blue-Green Deployment Monitor",
    "panels": [
      {
        "title": "Active Environment",
        "targets": [
          {
            "expr": "up{job=\\"nginx-test-app\\"}"
          }
        ],
        "type": "stat"
      },
      {
        "title": "Memory Usage Comparison",
        "targets": [
          {
            "expr": "jvm_memory_used_bytes{area=\\"heap\\",container_name=~\\"nginx-test-.*\\"}"
          }
        ],
        "type": "graph"
      }
    ]
  }
}

```

### 9.8 알람 설정

### Grafana Alert 설정 예시

```yaml
# 메모리 사용률 80% 초과 알람
- alert: HighMemoryUsage
  expr: (jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"}) > 0.8
  for: 5m
  annotations:
    summary: "High memory usage detected"
    description: "Memory usage is above 80% for more than 5 minutes"

# API 응답시간 1초 초과 알람
- alert: SlowAPIResponse
  expr: histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m])) > 1
  for: 5m
  annotations:
    summary: "API response time is too slow"
    description: "95th percentile response time is over 1 second"

# 에러율 5% 초과 알람
- alert: HighErrorRate
  expr: |
    sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
    /
    sum(rate(http_server_requests_seconds_count[5m])) > 0.05
  for: 5m
  annotations:
    summary: "High error rate detected"
    description: "Error rate is above 5%"

```

### 9.9 Blue-Green 배포 모니터링

### 배포 중 확인할 주요 메트릭

1. **새 환경 시작 시점 확인**
    
    ```
    changes(up{job="nginx-test-app"}[10m])
    
    ```
    
2. **Blue/Green 메모리 사용량 비교**
    
    ```
    jvm_memory_used_bytes{container_name="nginx-test-blue"}
    vs
    jvm_memory_used_bytes{container_name="nginx-test-green"}
    
    ```
    
3. **배포 중 에러율 모니터링**
    
    ```
    increase(http_server_requests_seconds_count{status=~"5.."}[1m])
    
    ```
    

### 9.10 성능 최적화

### Prometheus 최적화

```yaml
# prometheus.yml 추가 설정
global:
  scrape_interval: 30s  # 필요시 수집 주기 늘리기
  scrape_timeout: 10s

# 저장소 설정
storage:
  tsdb:
    retention.time: 15d  # 보관 기간 조정
    retention.size: 10GB  # 최대 크기 제한

```

### Grafana 최적화

```
# grafana.ini 설정
[dashboards]
min_refresh_interval = 10s  # 최소 새로고침 간격

[database]
max_open_conn = 25
max_idle_conn = 25

[rendering]
concurrent_render_limit = 4

```

### 9.11 트러블슈팅

```bash
# Prometheus 타겟 상태 확인
curl <http://localhost:9090/api/v1/targets>

# 메트릭 수집 확인
curl <http://localhost:18080/actuator/prometheus> | grep nginx_test

# Grafana 로그 확인
docker logs grafana -f

# Prometheus 설정 리로드
curl -X POST <http://localhost:9090/-/reload>

```

이제 완전한 모니터링 시스템이 구축되어 Blue-Green 배포의 전 과정을 실시간으로 모니터링하고 문제를 조기에 발견할 수 있습니다.

## 10. 권한 및 보안 설정

### 10.1 nginx 스위칭 권한

```bash
# nginx 스위칭 스크립트 생성
sudo vim /usr/local/bin/nginx-switch.sh

#!/bin/bash
cp /etc/nginx/sites-available/nginx-test /etc/nginx/sites-available/nginx-test.bak
sudo nginx -t && sudo systemctl reload nginx

# 실행 권한 부여
sudo chmod +x /usr/local/bin/nginx-switch.sh

# sudoers 설정
sudo visudo
# 다음 줄 추가:
jenkins ALL=(ALL) NOPASSWD: /usr/bin/cp /*/nginx/nginx-*.conf /etc/nginx/sites-available/nginx-test
jenkins ALL=(ALL) NOPASSWD: /usr/bin/ln -sf /etc/nginx/sites-available/nginx-test /etc/nginx/sites-enabled/nginx-test
jenkins ALL=(ALL) NOPASSWD: /usr/sbin/nginx -t
jenkins ALL=(ALL) NOPASSWD: /usr/bin/systemctl reload nginx
gitlab-runner ALL=(ALL) NOPASSWD: /usr/local/bin/nginx-switch.sh

```

### 10.2 방화벽 설정

```bash
# ufw 설정
sudo ufw allow 22/tcp    # SSH
sudo ufw allow 80/tcp    # HTTP
sudo ufw allow 443/tcp   # HTTPS
sudo ufw allow 8080/tcp  # Jenkins
sudo ufw allow 3000/tcp  # Grafana
sudo ufw enable

```

## 11. SSL 인증서 설정 (선택)

### 11.1 Let's Encrypt SSL 설정

```bash
# Certbot 설치
sudo apt install -y certbot python3-certbot-nginx

# SSL 인증서 발급
sudo certbot --nginx -d nginx-test.store -d api.nginx-test.store -d jenkins.nginx-test.store -d grafana.nginx-test.store

# 자동 갱신 설정
sudo systemctl enable certbot.timer

```

## 12. 시작하기

### 12.1 모든 서비스 시작

```bash
# MySQL 상태 확인 (EC2에 직접 설치된)
sudo systemctl status mysql
mysql -u ssafy -p -e "SHOW DATABASES;"

# 모니터링 스택 시작 (Prometheus, Grafana)
cd ~/nginx-test-project/infra/dev/monitoring
docker-compose up -d

# GitLab Runner 상태 확인
sudo gitlab-runner status

# Jenkins 상태 확인
sudo systemctl status jenkins

```

### 12.2 Jenkins Job 생성

### 실행 흐름

```
GitLab Push
    ↓ (webhook)
nginx-test-ci-build
    ↓ (자동)
nginx-test-docker-build
    ↓ (자동)
nginx-test-deploy-build

```

1. **CI Build Job**: `nginx-test-ci-build`
    - Type: Pipeline
    - Pipeline script from SCM: Git
    - Script Path: `jenkins/ci-pipeline-shared.groovy`
    - 설정 절차
        
        ![image.png](attachment:16ee27fe-01d6-47ed-a62f-b2bb8a1a2051:image.png)
        
        ![image.png](attachment:55ebd894-e6c2-4485-a826-38cb43db16ae:image.png)
        
        ![image.png](attachment:14809235-9ff8-416c-9ac9-8ffae68d921c:image.png)
        
        ![image.png](attachment:b38945d8-9295-471e-aed6-6b855037c689:image.png)
        
        ![image.png](attachment:a7cc72e5-25c8-4d95-8792-f18778eb0128:image.png)
        
2. **Docker Build Job**: `nginx-test-docker-build`
    - Type: Pipeline
    - Pipeline script from SCM: Git
    - Script Path: `jenkins/docker-build.groovy`
    - 설정 절차
        
        ![image.png](attachment:0f451f6e-1144-4e7a-939d-7df3d1a91ff6:image.png)
        
        ![image.png](attachment:777fbd2d-5d98-469f-aa53-1199c2c3fad2:image.png)
        
        ![image.png](attachment:38ab732f-1fc9-4ca9-bfba-c0da3401a0df:image.png)
        
        ![image.png](attachment:e385d2e2-ca67-4357-bf62-b4029a52af5e:image.png)
        
        ![image.png](attachment:d2f9ebe2-d14a-4c84-a553-c955c2b2dfae:image.png)
        
3. **Deploy Job**: `nginx-test-deploy`
    - Type: Pipeline
    - Pipeline script from SCM: Git
    - Script Path: `jenkins/blue-green-deploy.groovy`
    - 설정 절차
        
        ![image.png](attachment:b3d90074-d83c-4176-b6d0-cbb0ab36a5e7:image.png)
        
        ![image.png](attachment:8f95ffef-9bf7-4f1f-abc5-6786a0fd4e0b:image.png)
        
        ![image.png](attachment:1fe88bcf-d8de-404a-af20-fc665e3cdd30:image.png)
        
        ![image.png](attachment:61956dc8-0bcd-4baf-abfb-e2bfba561c4b:image.png)
        
        ![image.png](attachment:e09d63a8-f329-49af-9918-337577c9dfce:image.png)
        

### 12.3 Gitlab Webhooks 설정

- GitLab 프로젝트 → Settings → Webhooks
    
    ```bash
    URL: <https://jenkins.nginx-test.store/project/nginx-test-ci-build>
    Trigger: Push events
    ```
    
- 설정 화면
    
    ![screencapture-lab-ssafy-01040307z-gitlab-runner-test-hooks-2025-08-26-16_33_54.png](attachment:e751dded-4ec9-4b6e-807b-4cf816d2f99d:screencapture-lab-ssafy-01040307z-gitlab-runner-test-hooks-2025-08-26-16_33_54.png)
    
    - 주요 항목
        1. url: jenkins의 trigger할 job url
        2. secret token: 해당 job의 secret token
        3. trigger > push events > wildcard pattern: `master/*` 가 아닌 `master` 로 설정하는게 맞음
        4. ssl verification: 체크 해제할 

### 12.4 첫 배포

```bash
# GitLab에 코드 푸시
git add .
git commit -m "Initial blue-green deployment setup"
git push origin main

# 배포 프로세스:
# 1. GitLab Runner가 테스트 실행 (자동)
# 2. Jenkins CI Build 트리거 (자동)
# 3. Docker Build 실행 (자동)
# 4. Blue-Green Deploy 실행 (자동)

```

## 13. 모니터링 및 로그 확인

### 13.1 서비스 URL

- API: http://api.nginx-test.store
- Jenkins: http://jenkins.nginx-test.store
- Grafana: http://grafana.nginx-test.store (admin/admin123)
- Prometheus: http://localhost:9090 (로컬 접근만 가능)

### 13.2 로그 확인

```bash
# GitLab Runner 로그
sudo gitlab-runner status
sudo journalctl -u gitlab-runner -f

# Jenkins 로그
sudo journalctl -u jenkins -f

# Docker 컨테이너 로그
docker logs nginx-test-blue
docker logs nginx-test-green
docker logs prometheus
docker logs grafana

# MySQL 로그 (EC2 직접 설치)
sudo tail -f /var/log/mysql/error.log

# Nginx 로그
sudo tail -f /var/log/nginx/nginx-test.access.log
sudo tail -f /var/log/nginx/nginx-test.error.log

```

### 13.3 상태 확인 명령어

```bash
# 서비스 상태
sudo systemctl status nginx jenkins gitlab-runner

# 컨테이너 상태
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

# 포트 확인
sudo netstat -tlnp | grep -E ':(80|443|3000|3306|8080|8081|8082|9090)'

# 디스크 사용량
df -h
du -sh /var/lib/docker
du -sh /var/lib/jenkins

# MySQL 연결 테스트 (EC2 직접 설치)
mysql -u ssafy -p -e "SELECT 1;"

```

## 14. 트러블슈팅

### 14.1 일반적인 문제 해결

```bash
# Jenkins 빌드 실패 시
# 1. Jenkins 로그 확인
sudo journalctl -u jenkins -n 50

# 2. 권한 문제 확인
ls -la /tmp/shared-workspace
sudo chown -R jenkins:jenkins /tmp/shared-workspace

# 3. Docker 권한 확인
groups jenkins  # docker 그룹에 포함되어 있어야 함

# GitLab Runner 문제
# 1. Runner 재등록
sudo gitlab-runner unregister --all-runners
sudo gitlab-runner register

# 2. 권한 확인
sudo usermod -aG docker gitlab-runner
sudo systemctl restart gitlab-runner

# Docker 컨테이너 시작 실패
# 1. 이미지 확인
docker images | grep nginx-test

# 2. 포트 충돌 확인
sudo lsof -i :8081
sudo lsof -i :8082

# 3. 환경 변수 확인
docker-compose -f docker/docker-compose-blue.yaml config

```

### 14.2 백업 및 복구

### 백업 스크립트 생성

```bash
#!/bin/bash
# /home/ubuntu/backup.sh

BACKUP_DIR="/backup/$(date +%Y%m%d-%H%M%S)"
mkdir -p $BACKUP_DIR

# MySQL 백업 (EC2 직접 설치된 MySQL)
mysqldump -u root -p --all-databases > $BACKUP_DIR/mysql-backup.sql

# Jenkins 백업
sudo tar -czf $BACKUP_DIR/jenkins-backup.tar.gz /var/lib/jenkins/jobs

# Docker 이미지 백업
docker save nginx-test:latest | gzip > $BACKUP_DIR/nginx-test-image.tar.gz

# 설정 파일 백업
tar -czf $BACKUP_DIR/configs.tar.gz ~/nginx-test-project/infra

# 오래된 백업 삭제 (30일)
find /backup -type d -mtime +30 -exec rm -rf {} +

echo "백업 완료: $BACKUP_DIR"

```

### Cron 설정

```bash
# 매일 새벽 3시 백업
chmod +x /home/ubuntu/backup.sh
crontab -e
# 추가:
0 3 * * * /home/ubuntu/backup.sh >> /var/log/backup.log 2>&1

```

## 15. 성능 최적화

### 15.1 Docker 리소스 제한

docker-compose 파일에 리소스 제한 추가:

```yaml
services:
  app-blue:
    # ... 기존 설정 ...
    deploy:
      resources:
        limits:
          cpus: '1'
          memory: 1G
        reservations:
          cpus: '0.5'
          memory: 512M

```

### 15.2 JVM 튜닝

.env 파일에서 JVM 옵션 조정:

```bash
JAVA_OPTS=-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=100

```

## 16. 완료 체크리스트

- [ ]  EC2 인스턴스 설정 완료
- [ ]  Docker & Docker Compose 설치
- [ ]  MySQL Docker 컨테이너 실행
- [ ]  GitLab Runner 설치 및 등록
- [ ]  Jenkins 설치 및 설정
- [ ]  Nginx 설치 및 설정
- [ ]  모니터링 스택 (Prometheus, Grafana) 구성
- [ ]  Jenkins Pipeline 작성
- [ ]  Blue-Green 배포 스크립트 작성
- [ ]  첫 배포 성공
- [ ]  SSL 인증서 설정 (선택)
- [ ]  백업 자동화 설정

## 17. 환경 변수 설정

### 17.1 .env.example

```bash
# Database
DB_HOST=localhost
DB_PORT=3306
DB_NAME=nginx-test
DB_USERNAME=ssafy
DB_PASSWORD=ssafy

# Application
SPRING_PROFILES_ACTIVE=production
SERVER_PORT=8080

# Monitoring
MANAGEMENT_SERVER_PORT=8080

# Domain
DOMAIN_NAME=nginx-test.store
API_DOMAIN_NAME=api.nginx-test.store
JENKINS_DOMAIN=jenkins.nginx-test.store
GRAFANA_DOMAIN=grafana.nginx-test.store

# Memory Settings
JAVA_OPTS=-Xms512m -Xmx1024m

# Logging
LOG_LEVEL=INFO

```

## 완료! 🎉

이제 GitLab Runner와 Jenkins를 함께 사용하는 완전한 Blue-Green 무중단 배포 시스템이 구축되었습니다. GitLab Runner는 빠른 테스트와 빌드 검증을, Jenkins는 안정적인 배포와 Blue-Green 전환을 담당합니다.