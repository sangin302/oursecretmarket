pipeline {
    agent any

    parameters {
        string(name: 'SERVICE_NAME', defaultValue: 'osm-frontend', description: '배포할 서비스 이름')
    }

    environment {
        IMAGE_NAME = "${params.SERVICE_NAME}:latest"
    }

    stages {
        stage('Verify Deployment Prerequisites') {
            steps {
                echo "🔍 Verifying deployment prerequisites"
                sh '''
                    # Docker 이미지 존재 확인
                    if ! docker images | grep -q "${SERVICE_NAME}.*latest"; then
                        echo "❌ Docker image not found: ${IMAGE_NAME}"
                        exit 1
                    fi
                    echo "✅ Docker image verified: ${IMAGE_NAME}"
                    
                    # 배포 스크립트 존재 확인
                    if [ ! -f "infra/dev/scripts/deploy.sh" ]; then
                        echo "❌ Deploy script not found: infra/dev/scripts/deploy.sh"
                        exit 1
                    fi
                    echo "✅ Deploy script verified"
                '''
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
                    docker ps --format "table {{.Names}}\\t{{.Status}}\\t{{.Ports}}" | grep frontend-

                    # 실행 중인 frontend 컨테이너의 포트 확인
                    CONTAINER_NAME=$(docker ps --filter "name=frontend-" --format "{{.Names}}")
                    if [ -z "$CONTAINER_NAME" ]; then
                        echo "❌ 실행 중인 frontend 컨테이너가 없습니다"
                        exit 1
                    fi

                    ACTIVE_PORT=$(docker port $CONTAINER_NAME | grep "80/tcp" | cut -d: -f2)
                    echo "✅ 활성 컨테이너: $CONTAINER_NAME, 포트: $ACTIVE_PORT"

                    # nginx 설정 확인
                    NGINX_PORT=$(grep "server localhost:" /etc/nginx/sites-enabled/frontend | head -1 | sed 's/.*localhost://;s/;.*//')
                    echo "✅ nginx 설정 포트: $NGINX_PORT"

                    # 포트 일치 확인
                    if [ "$ACTIVE_PORT" = "$NGINX_PORT" ]; then
                        echo "✅ nginx 설정과 컨테이너 포트가 일치합니다"
                    else
                        echo "⚠️ nginx 설정($NGINX_PORT)과 컨테이너 포트($ACTIVE_PORT)가 다릅니다"
                    fi

                    # 헬스 체크 (메인 페이지로 확인)
                    if curl -f http://localhost:$ACTIVE_PORT/ > /dev/null 2>&1; then
                        echo "✅ 헬스 체크 성공: 포트 $ACTIVE_PORT"
                    else
                        echo "❌ 헬스 체크 실패: 포트 $ACTIVE_PORT"
                        exit 1
                    fi
                '''
            }
        }

        stage('Cache Warm-up') {
            steps {
                echo "🔥 Warming up cache"
                sh '''
                    # 주요 페이지 미리 로드
                    curl -s http://localhost:3001/ > /dev/null || curl -s http://localhost:3002/ > /dev/null
                '''
            }
        }
    }

    post {
        success {
            echo "🎉 Frontend deployment completed successfully!"
        }
        failure {
            echo "❌ Frontend deployment failed!"
        }
        always {
            echo "🧹 Cleaning up deployment workspace"
        }
    }
}