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
                        chmod 644 .env
                        echo "✅ Environment file prepared for build"
                        
                        echo "🔍 Environment file verification:"
                        echo "📍 Current directory: $(pwd)"
                        echo "📁 File exists: $(ls -la .env 2>/dev/null && echo 'YES' || echo 'NO')"
                        echo "📋 File permissions: $(ls -la .env | awk '{print $1}')"
                        echo "📄 File size: $(ls -la .env | awk '{print $5}') bytes"
                        
                        echo "📋 Environment variables verification:"
                        echo "VITE_BACK_URL: $(grep -q '^VITE_BACK_URL=' .env && echo '✅ configured' || echo '❌ missing')"
                        echo "VITE_S3_BUCKET_NAME: $(grep -q '^VITE_S3_BUCKET_NAME=' .env && echo '✅ configured' || echo '❌ missing')"
                        echo "VITE_S3_REGION: $(grep -q '^VITE_S3_REGION=' .env && echo '✅ configured' || echo '❌ missing')"
                        echo "VITE_S3_ACCESS_KEY_ID: $(grep -q '^VITE_S3_ACCESS_KEY_ID=' .env && echo '✅ configured' || echo '❌ missing')"
                        echo "VITE_S3_SECRET_ACCESS_KEY: $(grep -q '^VITE_S3_SECRET_ACCESS_KEY=' .env && echo '✅ configured' || echo '❌ missing')"
                        
                        echo "=== S3 Environment Variables Detail Check ==="
                        echo "VITE_S3_REGION exists: $(grep '^VITE_S3_REGION=' .env || echo 'NOT FOUND')"
                        echo "VITE_S3_BUCKET_NAME exists: $(grep '^VITE_S3_BUCKET_NAME=' .env || echo 'NOT FOUND')"
                        echo "VITE_S3_ACCESS_KEY_ID exists: $(grep '^VITE_S3_ACCESS_KEY_ID=' .env || echo 'NOT FOUND')"
                        echo "VITE_S3_SECRET_ACCESS_KEY exists: $(grep '^VITE_S3_SECRET_ACCESS_KEY=' .env || echo 'NOT FOUND')"
                        
                        echo "🧪 Node.js environment variable test:"
                        if command -v node >/dev/null 2>&1; then
                            echo "const dotenv = require('dotenv'); dotenv.config(); console.log('VITE_BACK_URL loaded:', process.env.VITE_BACK_URL || 'undefined'); console.log('VITE_S3_BUCKET_NAME loaded:', process.env.VITE_S3_BUCKET_NAME || 'undefined');" > test-env.js
                            node test-env.js 2>/dev/null || echo "⚠️ dotenv test skipped (module not available)"
                            rm -f test-env.js
                        else
                            echo "⚠️ Node.js not available for environment test"
                        fi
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
                        echo "🔍 Pre-build environment check:"
                        echo "📁 .env file status: $(test -f .env && echo 'EXISTS' || echo 'MISSING')"
                        echo "📋 .env file content preview:"
                        head -3 .env 2>/dev/null || echo "❌ Cannot read .env file"
                        
                        echo "🚀 Starting Vite build..."
                        npm run build
                        
                        echo "✅ Build completed. Verifying build output..."
                        echo "📁 Dist directory: $(ls -la dist/ | head -5)"
                        echo "📊 Dist size: $(du -sh dist/)"
                    '''
                }
            }
        }

        stage('Verify Build & Copy to Shared Directory') {
            steps {
                echo "🔍 Verifying build artifacts and copying to shared directory"
                sh '''
                    echo "🧪 Build verification:"
                    
                    # 빌드된 JS 파일에서 환경변수 치환 확인
                    echo "📋 Checking environment variable substitution in build:"
                    if find dist/assets -name "*.js" -type f | head -1 >/dev/null 2>&1; then
                        if find dist/assets -name "*.js" -exec grep -l "fintech-osm" {} \\; 2>/dev/null | head -1; then
                            echo "✅ Environment variables found in build files"
                            echo "📄 Sample URLs found:"
                            find dist/assets -name "*.js" -exec grep -h "fintech-osm" {} \\; 2>/dev/null | head -3 || echo "No specific URLs found"
                        else
                            echo "❌ Environment variables NOT found in build files"
                        fi
                        
                        echo "🔍 Checking for undefined values:"
                        if find dist/assets -name "*.js" -exec grep -l "undefined" {} \\; 2>/dev/null | head -1; then
                            echo "⚠️ undefined values found in build - check configuration"
                        else
                            echo "✅ No undefined values detected"
                        fi
                    else
                        echo "❌ No JavaScript files found in dist/assets/"
                    fi
                    
                    echo "📊 Build artifacts summary:"
                    echo "📁 Total files: $(find dist -type f | wc -l)"
                    echo "📁 JS files: $(find dist -name '*.js' | wc -l)"
                    echo "📁 CSS files: $(find dist -name '*.css' | wc -l)"
                    echo "📊 Largest files:"
                    ls -lhS dist/assets/ | head -3
                    
                    echo "📤 Copying to shared directory..."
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
ENV_VARS_FOUND=$(find dist/assets -name "*.js" -exec grep -l "fintech-osm" {} \\; 2>/dev/null | wc -l)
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