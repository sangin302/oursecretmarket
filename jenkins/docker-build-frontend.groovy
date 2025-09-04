pipeline {
    agent any

    parameters {
        string(name: 'SERVICE_NAME', defaultValue: 'osm-frontend', description: '빌드할 서비스 이름')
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
                    if [ ! -d "${SHARED_DIR}/dist" ]; then
                        echo "❌ No dist directory found in shared workspace"
                        exit 1
                    fi

                    cp -r ${SHARED_DIR}/* .
                    echo "✅ Build artifacts copied to workspace"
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

                        # 이미지 크기 최적화 확인
                        docker images ${SERVICE_NAME} --format "table {{.Repository}}\\t{{.Tag}}\\t{{.Size}}"
                    '''
                }
            }
        }

        stage('Image Security Scan') {
            steps {
                echo "🔍 Scanning Docker image for vulnerabilities"
                sh '''
                    # Trivy 설치 확인 및 스캔 (선택사항)
                    if command -v trivy &> /dev/null; then
                        trivy image --severity HIGH,CRITICAL ${IMAGE_NAME} || true
                    else
                        echo "⚠️ Trivy not installed, skipping security scan"
                    fi
                '''
            }
        }
    }

    post {
        success {
            echo "🎉 Docker build completed successfully!"
            // build job: 'osm-deploy', wait: false
        }
        failure {
            echo "❌ Docker build failed!"
        }
    }
}