# Production stage - Jenkins에서 미리 빌드된 dist 사용
FROM nginx:alpine

# 타임존 설정
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Seoul /etc/localtime && \
    echo "Asia/Seoul" > /etc/timezone && \
    apk del tzdata

# React SPA용 nginx 설정 복사
COPY nginx-spa.conf /etc/nginx/conf.d/default.conf

# Jenkins에서 빌드된 파일 직접 복사 (환경변수 포함)
COPY dist /usr/share/nginx/html

# 헬스체크 파일 생성
RUN echo "healthy" > /usr/share/nginx/html/health

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
