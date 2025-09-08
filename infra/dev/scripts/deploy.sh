#!/bin/bash

set -e

echo "🚀 BLUE/GREEN 배포 시작"
echo "⏰ 시작 시간: $(date '+%Y-%m-%d %H:%M:%S')"

# nginx 설정 파일 경로
NGINX_SITES_AVAILABLE="/etc/nginx/sites-available"
NGINX_SITES_ENABLED="/etc/nginx/sites-enabled"
NGINX_SITE_NAME="fintech-osm"

# 디버그 모드 설정 (실패 시 컨테이너 유지)
DEBUG_MODE="${DEBUG_MODE:-false}"

# 현재 활성 환경 확인
CURRENT_ENV=""
BLUE_RUNNING=false
GREEN_RUNNING=false

if docker ps --format "table {{.Names}}" | grep -q "fintech-osm-blue"; then
    BLUE_RUNNING=true
fi

if docker ps --format "table {{.Names}}" | grep -q "fintech-osm-green"; then
    GREEN_RUNNING=true
fi

# 환경 상태에 따른 처리
if [ "$BLUE_RUNNING" = true ] && [ "$GREEN_RUNNING" = true ]; then
    echo "⚠️ 두 환경 모두 실행 중입니다. green 환경을 중지합니다..."
    docker compose -p fintech-osm-green -f docker/docker-compose-green.yaml down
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
docker compose -p fintech-osm-${NEW_ENV} -f docker/docker-compose-${NEW_ENV}.yaml up -d

# 컨테이너 시작 대기
echo "⏳ 컨테이너 시작 대기중..."
sleep 10

# 컨테이너 상태 확인
echo "🔍 컨테이너 상태 확인:"
docker ps -a | grep fintech-osm-${NEW_ENV}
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
    CONTAINER_STATUS=$(docker inspect --format='{{.State.Status}}' fintech-osm-${NEW_ENV} 2>/dev/null || echo "unknown")
    CONTAINER_RESTART_COUNT=$(docker inspect --format='{{.RestartCount}}' fintech-osm-${NEW_ENV} 2>/dev/null || echo "0")

    # 재시작 감지
    if [ "$CONTAINER_RESTART_COUNT" -gt "$RESTART_COUNT" ]; then
        echo "⚠️ 컨테이너가 재시작되었습니다! (재시작 횟수: $CONTAINER_RESTART_COUNT)"
        RESTART_COUNT=$CONTAINER_RESTART_COUNT
        echo "🔍 재시작 후 로그 (최근 30줄):"
        docker logs fintech-osm-${NEW_ENV} --tail 30 2>&1
        echo ""
    fi

    if [ "$CONTAINER_STATUS" != "running" ]; then
        echo "⏳ 컨테이너 시작 대기 중... (시도 $ATTEMPT/$MAX_ATTEMPTS, 상태: $CONTAINER_STATUS)"

        # 컨테이너가 종료된 경우 종료 코드 확인
        if [ "$CONTAINER_STATUS" = "exited" ]; then
            EXIT_CODE=$(docker inspect --format='{{.State.ExitCode}}' fintech-osm-${NEW_ENV} 2>/dev/null || echo "unknown")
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
        docker logs fintech-osm-${NEW_ENV} --tail 20 2>&1
        echo ""

        # 프로세스 확인
        echo "🔍 Java 프로세스 확인:"
        docker exec fintech-osm-${NEW_ENV} ps aux 2>/dev/null | grep java || echo "Java 프로세스를 찾을 수 없음"
        echo ""

        # 메모리 사용량 확인
        echo "🔍 컨테이너 리소스 사용량:"
        docker stats fintech-osm-${NEW_ENV} --no-stream || echo "리소스 확인 실패"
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
    docker logs fintech-osm-${NEW_ENV} 2>&1
    echo "========================================="
    echo ""

    # 컨테이너 상세 정보
    echo "🔍 컨테이너 상세 정보:"
    echo "========================================="
    docker inspect fintech-osm-${NEW_ENV} | jq '{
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
    }' 2>/dev/null || docker inspect fintech-osm-${NEW_ENV}
    echo "========================================="
    echo ""

    # 환경 변수 확인
    echo "🔍 컨테이너 환경 변수:"
    echo "========================================="
    docker exec fintech-osm-${NEW_ENV} printenv 2>/dev/null | sort || echo "환경 변수 확인 실패"
    echo "========================================="
    echo ""

    # 디스크 사용량
    echo "🔍 컨테이너 내부 디스크 사용량:"
    echo "========================================="
    docker exec fintech-osm-${NEW_ENV} df -h 2>/dev/null || echo "디스크 사용량 확인 실패"
    echo "========================================="
    echo ""

    # 네트워크 연결 확인
    echo "🔍 네트워크 연결 상태:"
    echo "========================================="
    docker exec fintech-osm-${NEW_ENV} netstat -tuln 2>/dev/null || echo "네트워크 상태 확인 실패"
    echo "========================================="
    echo ""

    # 최근 이벤트
    echo "🔍 Docker 이벤트 (최근 10분):"
    echo "========================================="
    docker events --since 10m --until now --filter container=fintech-osm-${NEW_ENV} || echo "이벤트 확인 실패"
    echo "========================================="
    echo ""

    # 디버그 모드에서는 컨테이너를 제거하지 않음
    if [ "$DEBUG_MODE" = "true" ]; then
        echo "⚠️ 디버그 모드: 컨테이너를 유지합니다."
        echo "📌 실패한 컨테이너 확인 방법:"
        echo "   - 로그 확인: docker logs fintech-osm-${NEW_ENV}"
        echo "   - 컨테이너 접속: docker exec -it fintech-osm-${NEW_ENV} bash"
        echo "   - 컨테이너 상태: docker inspect fintech-osm-${NEW_ENV}"
        echo "   - 컨테이너 제거: docker compose -p fintech-osm-${NEW_ENV} -f docker/docker-compose-${NEW_ENV}.yaml down"
    else
        echo "🔄 컨테이너를 제거합니다..."
        docker compose -p fintech-osm-${NEW_ENV} -f docker/docker-compose-${NEW_ENV}.yaml down
    fi

    exit 1
fi

# nginx 설정 업데이트
echo "🔧 nginx 설정 업데이트 중..."
if [ -f "$(pwd)/nginx/fintech-osm-${NEW_ENV}.conf" ]; then
    sudo cp $(pwd)/nginx/fintech-osm-${NEW_ENV}.conf ${NGINX_SITES_AVAILABLE}/${NGINX_SITE_NAME}
    sudo ln -sf ${NGINX_SITES_AVAILABLE}/${NGINX_SITE_NAME} ${NGINX_SITES_ENABLED}/${NGINX_SITE_NAME}

    if sudo nginx -t; then
        sudo systemctl reload nginx
        echo "✅ nginx 재로드 완료"
    else
        echo "❌ nginx 설정 테스트 실패"
        # 롤백
        if [ "$CURRENT_ENV" != "" ]; then
            sudo cp $(pwd)/nginx/fintech-osm-${OLD_ENV}.conf ${NGINX_SITES_AVAILABLE}/${NGINX_SITE_NAME}
            sudo ln -sf ${NGINX_SITES_AVAILABLE}/${NGINX_SITE_NAME} ${NGINX_SITES_ENABLED}/${NGINX_SITE_NAME}
            sudo systemctl reload nginx
        fi

        # 디버그 모드에서는 컨테이너를 유지
        if [ "$DEBUG_MODE" != "true" ]; then
            docker compose -p fintech-osm-${NEW_ENV} -f docker/docker-compose-${NEW_ENV}.yaml down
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
    docker compose -p fintech-osm-${OLD_ENV} -f docker/docker-compose-${OLD_ENV}.yaml down --remove-orphans || true
fi

echo ""
echo "🎉 배포가 성공적으로 완료되었습니다!"
echo "   이전: ${CURRENT_ENV:-없음} → 신규: $NEW_ENV (포트 $NEW_PORT)"
echo "   완료 시간: $(date '+%Y-%m-%d %H:%M:%S')"

# Final verification
echo ""
echo "📊 최종 상태:"
docker ps --filter "name=fintech-osm" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

# 헬스 체크 엔드포인트 응답 확인
echo ""
echo "🏥 헬스 체크 응답:"
curl -s http://localhost:${NEW_PORT}/health-check | jq . 2>/dev/null || echo "JSON 파싱 실패"

# 성공적으로 종료
exit 0
