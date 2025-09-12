pipeline {
    agent any

    parameters {
        string(name: 'BRANCH_NAME', defaultValue: 'ai/develop', description: '빌드할 브랜치')
        string(name: 'SHARED_WORKSPACE', defaultValue: '/tmp/shared-workspace', description: '공유 작업 공간 디렉토리')
        string(name: 'SERVICE_NAME', defaultValue: 'ai-service', description: '서비스 이름')
    }

    environment {
        SHARED_DIR = "${params.SHARED_WORKSPACE}/${params.SERVICE_NAME}"
        PYTHON_VERSION = '3.11'
        VIRTUAL_ENV = "${WORKSPACE}/venv"
    }

    stages {
        stage('Setup Python Environment') {
            steps {
                echo "🐍 Setting up Python environment"
                sh '''
                    python3 -m venv ${VIRTUAL_ENV}
                    source ${VIRTUAL_ENV}/bin/activate
                    pip install --upgrade pip
                    pip install -r requirements.txt
                    echo "✅ Python dependencies installed"
                '''
            }
        }

        stage('Code Quality Check') {
            steps {
                echo "🔍 Running code quality checks"
                sh '''
                    source ${VIRTUAL_ENV}/bin/activate
                    echo "📋 Running ruff (linting)..."
                    ruff check app/ || echo "⚠️ Ruff found issues"
                    
                    echo "📋 Running black (formatting check)..."
                    black --check app/ || echo "⚠️ Code formatting issues found"
                    
                    echo "📋 Running mypy (type checking)..."
                    mypy app/ || echo "⚠️ Type checking issues found"
                '''
            }
        }

        stage('Run Tests') {
            steps {
                echo "🧪 Running AI service tests"
                sh '''
                    source ${VIRTUAL_ENV}/bin/activate
                    pytest tests/ --junitxml=test-results.xml --cov=app --cov-report=xml --cov-report=html -v
                    echo "✅ Tests completed"
                '''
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
                    
                    # 테스트 결과 복사 (선택사항)
                    [ -f test-results.xml ] && cp test-results.xml ${SHARED_DIR}/ || echo "No test results to copy"
                    [ -d htmlcov ] && cp -r htmlcov ${SHARED_DIR}/ || echo "No coverage report to copy"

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

        stage('Test Results') {
            steps {
                script {
                    // pytest 결과 처리
                    if (fileExists('test-results.xml')) {
                        junit 'test-results.xml'
                        echo "✅ Test results published"
                    } else {
                        echo "⚠️ No test results found - skipping test report"
                    }
                    
                    // 커버리지 리포트 처리 (선택사항)
                    if (fileExists('coverage.xml')) {
                        publishCoverage adapters: [coberturaAdapter('coverage.xml')], sourceFileResolver: sourceFiles('STORE_LAST_BUILD')
                        echo "✅ Coverage report published"
                    }
                }
            }
        }
    }

    post {
        success {
            echo "🎉 AI service CI build completed successfully!"
            echo "📊 Build artifacts ready for Docker image creation"
        }
        failure {
            echo "❌ AI service CI build failed!"
            echo "📋 Check logs for Python/pytest/code quality issues"
        }
        always {
            // 가상환경 정리
            sh 'rm -rf ${VIRTUAL_ENV} || true'
            cleanWs()
        }
    }
}
