# CodeRabbit GitLab Integration 가이드

## 1. CodeRabbit 개요

### CodeRabbit이란?

- AI 기반 자동 코드 리뷰 도구
- MR(Merge Request) 생성 시 자동으로 코드 분석 및 피드백 제공
- 보안, 성능, 코드 품질을 자동으로 검사

### 주요 특징

- 🔍 **자동 코드 리뷰**: MR 생성 즉시 AI 분석 시작
- 💬 **대화형 피드백**: 봇과 실시간 상호작용 (Pro 플랜)
- 📊 **20+ 분석 도구**: 다양한 정적 분석 도구 통합
- 🛠️ **즉시 적용 가능한 제안**: 제안사항을 바로 커밋 가능

---

## 2. 설정 준비사항

### 필요한 것들

- GitLab 계정 (Developer 이상 권한)
- GitLab Group 또는 Project
- Group Access Token (권장) 또는 Personal Access Token

---

## 3. GitLab Group Access Token 생성 ⭐

### 3.1 Group으로 이동

```
GitLab → Groups → 해당 그룹 선택

```

### 3.2 Access Token 생성

1. **Group Settings → Access Tokens**
2. **"Add new token" 클릭**
3. **토큰 설정**:
    
    ```
    Token name: CodeRabbit IntegrationExpiration date: 1년 (또는 원하는 기간)Select a role: MaintainerSelect scopes:✅ api✅ read_api✅ read_repository✅ write_repository
    
    ```
    
    ![screencapture-lab-ssafy-01040307z-gitlab-runner-test-settings-access-tokens-2025-09-01-00_56_05.png](attachment:8610cbb0-b472-48ca-9f3d-6141e716a9f6:screencapture-lab-ssafy-01040307z-gitlab-runner-test-settings-access-tokens-2025-09-01-00_56_05.png)
    
4. **"Create group access token" 클릭**
5. **생성된 토큰 복사 (한 번만 표시됨!)**
    
    ![screencapture-lab-ssafy-01040307z-gitlab-runner-test-settings-access-tokens-2025-09-01-00_57_27.png](attachment:df963342-9f85-49a5-826d-5c229a8719d4:screencapture-lab-ssafy-01040307z-gitlab-runner-test-settings-access-tokens-2025-09-01-00_57_27.png)
    

### 3.3 자동 생성되는 봇 사용자

- GitLab이 자동으로 봇 사용자 생성
- 이름: `group_1138301_bot_xxxx` 형태
- 이 봇이 CodeRabbit 리뷰를 작성

---

## 4. CodeRabbit 계정 생성 및 설정

### 4.1 CodeRabbit 가입

1. **https://coderabbit.ai 접속**
2. **"Get started free" 클릭**
    
    ![image.png](attachment:dfa9f1ea-045c-4df2-aea1-046c818b5d2a:image.png)
    
3. **GitLab으로 로그인**
    - Self-hosted GitLab 선택
    - GitLab URL: `https://lab.ssafy.com`
        
        ![image.png](attachment:7415fb4c-eb56-41b5-8827-6dda9f2f2e0a:image.png)
        
        ![image.png](attachment:39eaf3ca-5ae1-4068-8e55-0d10671eac1f:image.png)
        
        ![image.png](attachment:c0d886b5-a440-44de-9099-7a2df01c2dd1:image.png)
        
        ![image.png](attachment:b768dfe1-713a-4591-bbc2-da52122fbee3:image.png)
        
        ![image.png](attachment:ca611399-31c6-40c5-b1c2-08ae9ccc5983:image.png)
        
        ![image.png](attachment:29bc815e-4c8e-420e-9ece-967b60888569:image.png)
        

### 4.2 Organization 설정

1. **Organization 생성 또는 선택**
    
    ![image.png](attachment:b0ef3a43-2bda-4410-bee9-9e84192f93be:image.png)
    
    ![image.png](attachment:c1afe492-e183-4bc7-8320-75070ba39722:image.png)
    
2. **GitLab 연동 설정**:
    
    ```
    Organization Settings → GitLab User
    
    ```
    
3. **Access Token 입력**:
    - 3단계에서 생성한 Group Access Token 입력
    - "Save" 클릭

---

## 5. Repository 연결

### 5.1 Repository 추가

1. **Repositories 페이지 이동**
    
    ```
    https://app.coderabbit.ai/repositories
    
    ```
    
2. **Subgroup 선택**: `code_rabbit_test`
3. **"Install Group" 클릭**
4. **원하는 repository 선택**

### 5.2 자동 설정되는 것들

- Webhook 자동 생성
- 봇 사용자 권한 설정
- 기본 리뷰 규칙 적용

---

## 6. 프로젝트별 설정 (선택사항)

### 6.1 `.coderabbit.yaml` 파일 생성

프로젝트 루트에 파일 생성:

```yaml
# .coderabbit.yaml
version: "1"
language: "ko"

reviews:
  auto_review:
    enabled: true
    drafts: false

path_filters:
  excluded:
    - "build/"
    - "*.log"
    - "node_modules/"

review_instructions: |
  다음 사항을 중점적으로 검토해주세요:
  1. 보안 취약점
  2. 성능 이슈
  3. 코드 가독성
  4. 베스트 프랙티스

```

---

## 7. 사용 방법

### 7.1 자동 리뷰

1. 코드 변경 후 MR 생성
2. 2-5분 내 CodeRabbit이 자동으로 리뷰 작성
3. MR 페이지에서 리뷰 확인

### 7.2 수동 상호작용 (Pro 플랜)

```
@coderabbit 이 코드의 보안 이슈를 확인해줘
@coderabbit 더 나은 구현 방법을 제안해줘

```

---

## 8. 플랜 정보

### Free 플랜

- ✅ 기본 자동 코드 리뷰
- ✅ Organization 4 seats
- ❌ Chat 기능
- ❌ 고급 분석 도구

### Pro 플랜

- ✅ 모든 Free 기능
- ✅ 무제한 seats
- ✅ Chat 기능
- ✅ 고급 보안/성능 분석
- 💰 $30/월 per contributing developer

### 중요: Seat 할당

- **1개 seat만 있어도** 해당 repository의 모든 MR에 리뷰 제공
- Seat은 CodeRabbit 대시보드 접근 권한
- 팀원 모두가 리뷰 혜택을 받음

---

## 9. 트러블슈팅

### CodeRabbit이 작동하지 않을 때

1. **Webhook 확인**
    
    ```
    Project Settings → Webhooks → CodeRabbit webhook 상태
    
    ```
    
2. **Access Token 확인**
    - 만료되지 않았는지
    - 올바른 권한이 있는지
3. **봇 사용자 권한**
    - Group/Project Members에서 봇 사용자 확인
    - Maintainer 권한 필요

### 리뷰가 느릴 때

- 첫 리뷰는 10-20분 소요 가능
- 대용량 MR은 더 오래 걸림
- `.coderabbit.yaml`로 파일 수 제한 가능

---

## 10. 핵심 포인트 정리

1. **Group Access Token 사용** (Personal Token보다 권장)
2. **1개 seat으로도 팀 전체가 혜택**
3. **Free 플랜으로도 기본 리뷰는 충분**
4. **설정은 한 번만, 이후 자동화**
5. **봇 사용자가 자동 생성되어 리뷰 작성**

이제 MR을 생성하면 자동으로 CodeRabbit이 코드를 분석하고 리뷰를 제공합니다!