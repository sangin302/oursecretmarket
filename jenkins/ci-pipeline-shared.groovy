pipeline {
    agent {
        docker {
            image 'python:3.11-slim'
            args '-u root --name ai-ci-${BUILD_NUMBER}'
        }
    }

    parameters {
        string(name: 'BRANCH_NAME', defaultValue: 'ai/develop', description: '빌드할 브랜치')
        string(name: 'SHARED_WORKSPACE', defaultValue: '/tmp/shared-workspace', description: '공유 작업 공간 디렉토리')
        string(name: 'SERVICE_NAME', defaultValue: 'ai-service', description: '서비스 이름')
    }

    environment {
        SHARED_DIR = "${params.SHARED_WORKSPACE}/${params.SERVICE_NAME}"
        PYTHON_VERSION = '3.11'
    }

    stages {
        stage('Setup Python Environment') {
            steps {
                echo "🐍 Setting up Python environment in Docker container"
                sh '''
                    pip install --upgrade pip
                    pip install -r requirements.txt
                    echo "✅ Python dependencies installed"
                '''
            }
        }

        // stage('Run Tests') {
        //     steps {
        //         echo "🧪 Running AI service tests"
        //         sh '''
        //             python -m pytest tests/ -v --tb=short
        //             echo "✅ Tests completed"
        //         '''
        //     }
        // }

        // Jenkinsfile의 'Run Tests' stage 부분을 아래 코드로 교체하세요.

        stage('Run Tests') {
            steps {
                echo "🧪 Running AI service tests"
                script {
                    // --collect-only로 테스트 개수만 확인하고, grep이 실패해도 에러가 나지 않도록 `|| true` 추가
                    def test_count = sh(
                        script: 'python -m pytest --collect-only tests/ | grep "collected" | awk \'{print $2}\' || echo 0',
                        returnStdout: true
                    ).trim()
                    
                    // test_count가 0이면 테스트를 건너뛰고, 0보다 크면 실행
                    if (test_count.toInteger() == 0) {
                        echo "⚠️ No tests found. Skipping test execution."
                    } else {
                        echo "▶️ Found ${test_count} tests. Running tests now."
                        sh 'python -m pytest tests/ -v --tb=short'
                    }
                }
            }
        }

        stage('Copy to Shared Directory') {
            steps {
                echo "📤 Copying AI service artifacts to shared directory"
                sh '''
                    mkdir -p ${SHARED_DIR}
                    rm -rf ${SHARED_DIR}/*
                    
                    # Python 소스코드 및 설정 파일 복사
                    cp -r app/ ${SHARED_DIR}/
                    cp requirements.txt ${SHARED_DIR}/
                    cp Dockerfile ${SHARED_DIR}/

cat > ${SHARED_DIR}/build-info.txt << EOF
BUILD_DATE=$(date)
BRANCH_NAME=${BRANCH_NAME}
BUILD_NUMBER=${BUILD_NUMBER}
GIT_COMMIT=${GIT_COMMIT}
PYTHON_VERSION=${PYTHON_VERSION}
SERVICE_TYPE=ai-service
EOF
                    echo "✅ AI service artifacts copied successfully"
                '''
            }
        }

        stage('Build Summary') {
            steps {
                echo "📊 AI service build summary"
                sh '''
                    echo "🎯 Build completed successfully"
                    echo "📦 Service: ai-service"
                    echo "🐍 Python: ${PYTHON_VERSION}"
                    echo "📂 Artifacts location: ${SHARED_DIR}"
                    echo "🐳 Container: python:3.11-slim"
                '''
            }
        }
    }

    post {
        success {
            echo "🎉 AI service CI build completed successfully!"
            echo "📊 Build artifacts ready for Docker image creation"
            echo "🐳 Container-based build ensures environment consistency"
        }
        failure {
            echo "❌ AI service CI build failed!"
            echo "📋 Check logs for Python/pytest issues"
        }
        always {
            cleanWs()
        }
    }
}