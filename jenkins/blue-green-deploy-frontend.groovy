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
                            echo "✅ Environment file preparedd"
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

                    # 활성 포트 확인
                    ACTIVE_CONFIG=$(ls -l /etc/nginx/sites-enabled/ | grep frontend | awk '{print $9}')
                    echo "✅ Active config: $ACTIVE_CONFIG"

                    # 헬스 체크
                    if [[ "$ACTIVE_CONFIG" == *"blue"* ]]; then
                        curl -f http://localhost:3001/health || exit 1
                    else
                        curl -f http://localhost:3002/health || exit 1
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
            sh 'rm -f infra/dev/.env || true'
        }
    }
}