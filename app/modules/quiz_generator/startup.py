"""
퀴즈 생성 시스템 시작 시 초기화
자동 파인튜닝 모니터링 시작 등
"""
import logging
from app.modules.quiz_generator.finetuning_monitor import get_auto_finetuning_system

logger = logging.getLogger(__name__)

def initialize_quiz_system():
    """퀴즈 생성 시스템 초기화"""
    try:
        logger.info("🚀 퀴즈 생성 시스템 초기화 시작")
        
        # 자동 파인튜닝 시스템 시작
        auto_ft_system = get_auto_finetuning_system()
        auto_ft_system.start_system()
        
        logger.info("✅ 퀴즈 생성 시스템 초기화 완료")
        logger.info(f"   - 현재 모델: {auto_ft_system.ft_manager.current_model}")
        logger.info(f"   - 자동 모니터링: 활성화")
        
        return True
        
    except Exception as e:
        logger.error(f"❌ 퀴즈 생성 시스템 초기화 실패: {e}")
        return False

def shutdown_quiz_system():
    """퀴즈 생성 시스템 종료"""
    try:
        logger.info("🛑 퀴즈 생성 시스템 종료 시작")
        
        # 자동 파인튜닝 시스템 중지
        auto_ft_system = get_auto_finetuning_system()
        auto_ft_system.stop_system()
        
        logger.info("✅ 퀴즈 생성 시스템 종료 완료")
        
    except Exception as e:
        logger.error(f"❌ 퀴즈 생성 시스템 종료 실패: {e}")
