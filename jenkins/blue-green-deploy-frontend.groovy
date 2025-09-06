pipeline {
    agent any

    parameters {
        string(name: 'SERVICE_NAME', defaultValue: 'osm-frontend', description: '배포할 서비스 이름')
    }

    environment {
        IMAGE_NAME = "${params.SERVICE_NAME}:latest"
    }

    stages {
        stage('Prepare Environment') {
            steps {
                dir('infra/dev') {
                    withCredentials([file(credentialsId: 'frontend-env-file', variable: 'ENV_FILE')]) {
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
                    docker ps --format "table {{.Names}}\\t{{.Status}}\\t{{.Ports}}" | grep frontend-

                    # 실행 중인 frontend 컨테이너의 포트 확인
                    CONTAINER_NAME=$(docker ps --filter "name=frontend-" --format "{{.Names}}")
                    if [ -z "$CONTAINER_NAME" ]; then
                        echo "❌ 실행 중인 frontend 컨테이너가 없습니다"
                        exit 1
                    fi

                    ACTIVE_PORT=$(docker port $CONTAINER_NAME | grep "80/tcp" | cut -d: -f2)
                    echo "✅ 활성 컨테이너: $CONTAINER_NAME, 포트: $ACTIVE_PORT"

                    # 헬스 체크
                    curl -f http://localhost:$ACTIVE_PORT/health || exit 1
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
            sh 'rm -f infra/dev/.env || true'
        }
    }
}