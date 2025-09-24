"""
로컬 테스트용 퀴즈 생성 스크립트
실제 서버 환경이 아닌 로컬에서 퀴즈 생성을 테스트할 수 있는 스크립트
"""
import os
import sys
import logging
from pathlib import Path

# 모든 SQLAlchemy 로그 완전 차단
os.environ['SQLALCHEMY_WARN_20'] = '0'
os.environ['SQLALCHEMY_SILENCE_UBER_WARNING'] = '1'

# 로깅 설정을 먼저 해야 함
import logging
logging.basicConfig(level=logging.INFO, format='%(message)s')

# SQLAlchemy 모든 로거 차단
for logger_name in ['sqlalchemy', 'sqlalchemy.engine', 'sqlalchemy.engine.Engine', 
                   'sqlalchemy.pool', 'sqlalchemy.dialects', 'sqlalchemy.orm']:
    logging.getLogger(logger_name).setLevel(logging.CRITICAL)
    logging.getLogger(logger_name).disabled = True

# 기타 불필요한 로그 차단
logging.getLogger('sentence_transformers').setLevel(logging.ERROR)
logging.getLogger('httpx').setLevel(logging.ERROR)

# 프로젝트 루트 디렉토리를 Python path에 추가
# tests/test_quiz_generator/test_local.py 기준으로 프로젝트 루트 찾기
project_root = Path(__file__).parent.parent.parent
sys.path.insert(0, str(project_root))

from app.modules.quiz_generator.service import NewsQuizGeneratorService
from app.core.database import SessionLocal

# 로깅 설정
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s',
    handlers=[
        logging.StreamHandler()
    ]
)

logger = logging.getLogger(__name__)

def test_environment_variables():
    """환경 변수 테스트"""
    required_vars = [
        'DB_USERNAME', 'DB_PASSWORD', 'DB_HOST', 'DB_PORT', 'DB_NAME',
        'OPENAI_API_KEY'
    ]
    
    missing_vars = []
    for var in required_vars:
        if not os.getenv(var):
            missing_vars.append(var)
    
    if missing_vars:
        logger.error(f"필수 환경 변수가 누락되었습니다: {missing_vars}")
        return False
    
    logger.info("환경 변수 확인 완료")
    return True

def test_database_connection():
    """데이터베이스 연결 테스트"""
    try:
        from sqlalchemy import text
        db = SessionLocal()
        try:
            # 간단한 쿼리로 연결 테스트
            db.execute(text("SELECT 1"))
            logger.info("데이터베이스 연결 성공")
            return True
        finally:
            db.close()
    except Exception as e:
        logger.error(f"데이터베이스 연결 실패: {e}")
        return False

def test_openai_connection():
    """OpenAI API 연결 테스트"""
    try:
        import openai
        client = openai.OpenAI(api_key=os.getenv('OPENAI_API_KEY'))
        
        # 간단한 API 호출로 연결 테스트
        response = client.chat.completions.create(
            model="gpt-4o",
            messages=[{"role": "user", "content": "Hello"}],
            max_tokens=5
        )
        
        logger.info("OpenAI API 연결 성공")
        return True
        
    except Exception as e:
        logger.error(f"OpenAI API 연결 실패: {e}")
        return False

def run_quiz_generation_test(news_count: int = 2):
    """퀴즈 생성 테스트"""
    try:
        logger.info(f"=== 퀴즈 생성 테스트 시작 (뉴스 {news_count}개) ===")
        
        service = NewsQuizGeneratorService()
        db = SessionLocal()
        
        try:
            # 퀴즈 생성 실행
            target_count = news_count * 3  # 뉴스당 3문제
            result = service.generate_daily_quizzes(db, target_count=target_count)
            
            # 결과 출력
            print("\n" + "="*50)
            print("🎯 퀴즈 생성 테스트 결과")
            print("="*50)
            print(f"📰 처리된 뉴스: {result.news_processed}개")
            print(f"📝 생성된 퀴즈: {result.generated}개")
            print(f"✅ 품질 통과: {result.qualified}개")
            print(f"💾 저장된 퀴즈: {result.saved}개")
            print(f"📊 성공률: {result.success_rate:.1f}%")
            print(f"⏱️ 소요 시간: {result.processing_time:.2f}초")
            print("="*50)
            
            return result
            
        finally:
            db.close()
            
    except Exception as e:
        logger.error(f"퀴즈 생성 테스트 실패: {e}")
        return None

def run_statistics_test():
    """통계 조회 테스트"""
    try:
        logger.info("=== 통계 조회 테스트 ===")
        
        service = NewsQuizGeneratorService()
        db = SessionLocal()
        
        try:
            stats = service.get_quiz_statistics(db)
            
            logger.info(f"전체 퀴즈 수: {stats.get('total_quizzes', 0)}")
            logger.info(f"객관식 퀴즈 수: {stats.get('multiple_choice_count', 0)}")
            logger.info(f"주관식 퀴즈 수: {stats.get('subjective_count', 0)}")
            logger.info(f"오늘 생성된 퀴즈 수: {stats.get('today_quizzes', 0)}")
            
            return stats
            
        finally:
            db.close()
            
    except Exception as e:
        logger.error(f"통계 조회 테스트 실패: {e}")
        return None

def run_recent_quizzes_test():
    """최근 퀴즈 조회 테스트"""
    try:
        logger.info("=== 최근 퀴즈 조회 테스트 ===")
        
        service = NewsQuizGeneratorService()
        db = SessionLocal()
        
        try:
            quizzes = service.get_recent_quizzes(db, limit=5)
            logger.info(f"최근 퀴즈 {len(quizzes)}개 조회 성공")
            
            for i, quiz in enumerate(quizzes, 1):
                # DB에서 가져온 type은 문자열이므로 직접 사용
                quiz_type = "객관식" if quiz.type == "OBJECTIVE" else "주관식"
                logger.info(f"{i}. {quiz_type} - {quiz.question[:50]}...")
            
            return quizzes
            
        finally:
            db.close()
            
    except Exception as e:
        logger.error(f"최근 퀴즈 조회 테스트 실패: {e}")
        return None

def run_training_data_statistics_test():
    """학습 데이터 통계 테스트"""
    try:
        logger.info("=== 학습 데이터 통계 테스트 ===")
        
        service = NewsQuizGeneratorService()
        stats = service.get_training_data_statistics()
        
        if stats:
            print("\n" + "="*50)
            print("📚 학습 데이터 통계")
            print("="*50)
            print(f"📁 총 파일 수: {stats.get('total_files', 0)}개")
            print(f"📝 총 퀴즈 수: {stats.get('total_quizzes', 0)}개")
            print(f"✅ 좋은 퀴즈: {stats.get('good_quizzes', 0)}개")
            print(f"❌ 나쁜 퀴즈: {stats.get('bad_quizzes', 0)}개")
            print(f"🔄 DPO 쌍: {stats.get('dpo_pairs', 0)}개")
            
            if stats.get('file_info'):
                print("\n📂 파일 상세:")
                for file_info in stats['file_info'][:5]:  # 최근 5개만
                    print(f"  - {file_info['file']}: {file_info['count']}개")
            
            print("="*50)
            logger.info("학습 데이터 통계 조회 성공")
        else:
            logger.warning("학습 데이터 통계가 비어있습니다.")
            
        return stats
        
    except Exception as e:
        logger.error(f"학습 데이터 통계 테스트 실패: {e}")
        return None

def main():
    """메인 테스트 함수"""
    print("=== 퀴즈 생성 로컬 테스트 ===")
    print("이 스크립트는 로컬 환경에서 퀴즈 생성 기능을 테스트합니다.")
    print()
    
    # 1. 환경 변수 확인
    if not test_environment_variables():
        print("❌ 환경 변수 테스트 실패")
        sys.exit(1)
    
    # 2. 데이터베이스 연결 확인
    if not test_database_connection():
        print("❌ 데이터베이스 연결 테스트 실패")
        sys.exit(1)
    
    # 3. OpenAI API 연결 확인
    if not test_openai_connection():
        print("❌ OpenAI API 연결 테스트 실패")
        sys.exit(1)
    
    # 4. 기존 통계 확인
    logger.info("기존 통계 확인...")
    run_statistics_test()
    
    # 5. 최근 퀴즈 확인
    logger.info("최근 퀴즈 확인...")
    run_recent_quizzes_test()
    
    # 6. 퀴즈 생성 테스트 (사용자 입력)
    try:
        news_count = input("\n테스트할 뉴스 개수를 입력하세요 (기본값: 2): ").strip()
        if not news_count:
            news_count = 2
        else:
            news_count = int(news_count)
            if news_count < 1 or news_count > 10:
                logger.warning("뉴스 개수는 1-10 사이로 설정합니다.")
                news_count = min(max(news_count, 1), 10)
    except ValueError:
        logger.warning("잘못된 입력입니다. 기본값 2를 사용합니다.")
        news_count = 2
    
    # 7. 실제 퀴즈 생성 테스트
    result = run_quiz_generation_test(news_count)
    
    if result and result.generated > 0:
        print("\n=== 테스트 완료 ===")
        print(f"✅ 성공적으로 {result.saved}개의 퀴즈가 생성되었습니다!")
        
        # 8. 업데이트된 통계 확인
        logger.info("업데이트된 통계 확인...")
        run_statistics_test()
        
        # 9. 새로 생성된 퀴즈 확인
        logger.info("새로 생성된 퀴즈 확인...")
        run_recent_quizzes_test()
        
        # 10. 학습 데이터 통계 확인
        logger.info("학습 데이터 통계 확인...")
        run_training_data_statistics_test()
        
    else:
        print("\n❌ 테스트 실패")
        sys.exit(1)

if __name__ == "__main__":
    main()
