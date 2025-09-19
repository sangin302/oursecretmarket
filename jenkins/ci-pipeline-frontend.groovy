pipeline {
    agent any

    parameters {
        string(name: 'BRANCH_NAME', defaultValue: 'main', description: '빌드할 브랜치')
        string(name: 'SHARED_WORKSPACE', defaultValue: '/tmp/shared-workspace', description: '공유 작업 공간 디렉토리')
        string(name: 'SERVICE_NAME', defaultValue: 'osm-frontend', description: '서비스 이름')
    }

    environment {
        SHARED_DIR = "${params.SHARED_WORKSPACE}/${params.SERVICE_NAME}"
        NODE_VERSION = '22'
        NPM_CONFIG_CACHE = "${WORKSPACE}/.npm"
    }

    stages {
        stage('Environment Setup') {
            steps {
                echo "🔧 Setting up Node.js environment"
                nodejs(nodeJSInstallationName: "NodeJS-${NODE_VERSION}") {
                    sh '''
                        node --version
                        npm --version
                    '''
                }
            }
        }

        stage('Prepare Environment') {
            steps {
                echo "🔧 Preparing environment variables"
                withCredentials([file(credentialsId: 'frontend-env-file', variable: 'ENV_FILE')]) {
                    sh '''
                        cp "${ENV_FILE}" .env
                        chmod 600 .env
                        echo "✅ Environment file prepared for build"
                        
                        echo "📋 Verifying environment variables for build:"
                        echo "VITE_BACK_URL: $(grep -q '^VITE_BACK_URL=' .env && echo '✅ configured' || echo '❌ missing')"
                        echo "VITE_S3_BUCKET_NAME: $(grep -q '^VITE_S3_BUCKET_NAME=' .env && echo '✅ configured' || echo '❌ missing')"
                        echo "VITE_S3_REGION: $(grep -q '^VITE_S3_REGION=' .env && echo '✅ configured' || echo '❌ missing')"
                        echo "VITE_S3_ACCESS_KEY_ID: $(grep -q '^VITE_S3_ACCESS_KEY_ID=' .env && echo '✅ configured' || echo '❌ missing')"
                        echo "VITE_S3_SECRET_ACCESS_KEY: $(grep -q '^VITE_S3_SECRET_ACCESS_KEY=' .env && echo '✅ configured' || echo '❌ missing')"
                    '''
                }
            }
        }

        stage('Install Dependencies') {
            steps {
                echo "📦 Installing dependencies"
                nodejs(nodeJSInstallationName: "NodeJS-${NODE_VERSION}") {
                    sh '''
                        npm ci --cache .npm --prefer-offline
                    '''
                }
            }
        }

        stage('Lint & Type Check') {
            steps {
                echo "🔍 Running ESLint and TypeScript checks"
                nodejs(nodeJSInstallationName: "NodeJS-${NODE_VERSION}") {
                    sh '''
                        npm run lint
                    '''
                }
            }
        }

        stage('Build') {
            steps {
                echo "🔨 Building React application"
                nodejs(nodeJSInstallationName: "NodeJS-${NODE_VERSION}") {
                    sh '''
                        npm run build
                    '''
                }
            }
        }

        stage('Copy to Shared Directory') {
            steps {
                echo "📤 Copying build artifacts to shared directory"
                sh '''
                    mkdir -p ${SHARED_DIR}
                    rm -rf ${SHARED_DIR}/*
                    cp -r dist ${SHARED_DIR}/
                    cp Dockerfile ${SHARED_DIR}/

                    cat > ${SHARED_DIR}/build-info.txt << EOF
BUILD_DATE=$(date)
BRANCH_NAME=${BRANCH_NAME}
BUILD_NUMBER=${BUILD_NUMBER}
GIT_COMMIT=${GIT_COMMIT}
NODE_VERSION=${NODE_VERSION}
EOF
                '''
            }
        }
    }

    post {
        success {
            echo "🎉 CI Build completed successfully!"
            // build job: 'osm-docker-build', wait: false
        }
        failure {
            echo "❌ CI Build failed!"
        }
        always {
            sh 'rm -f .env || true'
            cleanWs()
        }
    }
}