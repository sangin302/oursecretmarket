"""
/api/v1/quiz/* 엔드포인트
퀴즈 생성, 조회, 정답 확인 등의 API 라우터
"""
from fastapi import APIRouter, Depends, HTTPException, BackgroundTasks
from sqlalchemy.orm import Session
from typing import List, Dict
import logging
import json

from app.core.database import get_db
from app.modules.quiz_generator.service import NewsQuizGeneratorService
from app.modules.quiz_generator.schemas import (
    QuizGenerationRequest, QuizGenerationResult, QuizResponse, 
    QuizGenerationStatus, LocalTestRequest, NewsWithQuizzes, QuizTypeEnum
)
from app.modules.quiz_generator.models import Quiz

# 로깅 설정
logger = logging.getLogger(__name__)

# 라우터 생성
router = APIRouter(prefix="/api/v1/quiz", tags=["Quiz Generator"])

# 서비스 인스턴스 (싱글톤 패턴)
quiz_service = None

def get_quiz_service() -> NewsQuizGeneratorService:
    """퀴즈 서비스 의존성 주입"""
    global quiz_service
    if quiz_service is None:
        quiz_service = NewsQuizGeneratorService()
    return quiz_service

@router.get("/", summary="퀴즈 생성 모듈 상태 확인")
async def health_check():
    """퀴즈 생성 모듈 상태 확인"""
    return {
        "status": "healthy",
        "message": "퀴즈 생성 모듈이 정상 작동 중입니다.",
        "module": "quiz_generator"
    }

@router.post("/generate", 
             response_model=QuizGenerationResult,
             summary="퀴즈 자동 생성",
             description="뉴스 데이터를 기반으로 객관식 2문제 + 주관식 1문제씩 자동 생성합니다.")
async def generate_quizzes(
    request: QuizGenerationRequest,
    db: Session = Depends(get_db),
    service: NewsQuizGeneratorService = Depends(get_quiz_service)
):
    """퀴즈 자동 생성"""
    try:
        logger.info(f"퀴즈 생성 요청: {request.target_count}개")
        
        # 퀴즈 생성 실행
        result = service.generate_daily_quizzes(db, target_count=request.target_count)
        
        logger.info(f"퀴즈 생성 완료: {result}")
        return result
        
    except Exception as e:
        logger.error(f"퀴즈 생성 실패: {e}")
        raise HTTPException(status_code=500, detail=f"퀴즈 생성 중 오류가 발생했습니다: {str(e)}")

@router.post("/generate/background",
             response_model=QuizGenerationStatus,
             summary="백그라운드 퀴즈 생성",
             description="퀴즈 생성을 백그라운드에서 실행합니다. (응답 속도 개선)")
async def generate_quizzes_background(
    request: QuizGenerationRequest,
    background_tasks: BackgroundTasks,
    db: Session = Depends(get_db),
    service: NewsQuizGeneratorService = Depends(get_quiz_service)
):
    """백그라운드에서 퀴즈 생성"""
    try:
        # 백그라운드 태스크로 퀴즈 생성 추가
        background_tasks.add_task(
            service.generate_daily_quizzes, 
            db, 
            request.target_count
        )
        
        return QuizGenerationStatus(
            status="processing",
            message=f"{request.target_count}개 퀴즈 생성이 백그라운드에서 시작되었습니다."
        )
        
    except Exception as e:
        logger.error(f"백그라운드 퀴즈 생성 실패: {e}")
        raise HTTPException(status_code=500, detail=f"백그라운드 작업 시작 실패: {str(e)}")

@router.get("/recent",
            response_model=List[QuizResponse],
            summary="최근 생성된 퀴즈 조회",
            description="최근에 생성된 퀴즈들을 조회합니다.")
async def get_recent_quizzes(
    limit: int = 10,
    db: Session = Depends(get_db),
    service: NewsQuizGeneratorService = Depends(get_quiz_service)
):
    """최근 생성된 퀴즈 조회"""
    try:
        quizzes = service.get_recent_quizzes(db, limit=limit)
        return [
            QuizResponse(
                id=quiz.id,
                question=quiz.question,
                type=QuizTypeEnum.OBJECTIVE if quiz.type == "OBJECTIVE" else QuizTypeEnum.SUBJECTIVE,
                difficulty=3,  # 기본값 사용 (실제 DB에 difficulty 없음)
                answer=quiz.answer,
                choices=json.loads(quiz.choice_list) if quiz.choice_list else None,
                explanation=quiz.explanation,
                news_id=quiz.news_id,
                created_at=quiz.created_at
            )
            for quiz in quizzes
        ]
    except Exception as e:
        logger.error(f"최근 퀴즈 조회 실패: {e}")
        raise HTTPException(status_code=500, detail=f"퀴즈 조회 실패: {str(e)}")

@router.get("/statistics",
            response_model=Dict,
            summary="퀴즈 생성 통계",
            description="퀴즈 생성 관련 통계 정보를 조회합니다.")
async def get_quiz_statistics(
    db: Session = Depends(get_db),
    service: NewsQuizGeneratorService = Depends(get_quiz_service)
):
    """퀴즈 생성 통계 조회"""
    try:
        return service.get_quiz_statistics(db)
    except Exception as e:
        logger.error(f"퀴즈 통계 조회 실패: {e}")
        raise HTTPException(status_code=500, detail=f"통계 조회 실패: {str(e)}")

@router.get("/quiz/{quiz_id}",
            response_model=QuizResponse,
            summary="특정 퀴즈 조회",
            description="퀴즈 ID로 특정 퀴즈를 조회합니다.")
async def get_quiz_by_id(
    quiz_id: int,
    db: Session = Depends(get_db)
):
    """특정 퀴즈 조회"""
    try:
        quiz = db.query(Quiz).filter(Quiz.id == quiz_id).first()
        if not quiz:
            raise HTTPException(status_code=404, detail="퀴즈를 찾을 수 없습니다.")
        
        return QuizResponse(
            id=quiz.id,
            question=quiz.question,
            type=QuizTypeEnum.OBJECTIVE if quiz.type == "OBJECTIVE" else QuizTypeEnum.SUBJECTIVE,
            difficulty=3,  # 기본값 사용 (실제 DB에 difficulty 없음)
            answer=quiz.answer,
            choices=json.loads(quiz.choice_list) if quiz.choice_list else None,
            explanation=quiz.explanation,
            news_id=quiz.news_id,
            created_at=quiz.created_at
        )
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"퀴즈 조회 실패 (ID: {quiz_id}): {e}")
        raise HTTPException(status_code=500, detail=f"퀴즈 조회 실패: {str(e)}")

@router.post("/test/local",
             response_model=QuizGenerationResult,
             summary="로컬 테스트용 퀴즈 생성",
             description="로컬 환경에서 테스트하기 위한 소규모 퀴즈 생성입니다.")
async def local_test_quiz_generation(
    request: LocalTestRequest,
    db: Session = Depends(get_db),
    service: NewsQuizGeneratorService = Depends(get_quiz_service)
):
    """로컬 테스트용 퀴즈 생성"""
    try:
        logger.info(f"로컬 테스트 퀴즈 생성: {request.news_count}개 뉴스")
        
        # 테스트용으로 작은 규모로 실행
        target_count = request.news_count * 3  # 뉴스당 3문제
        result = service.generate_daily_quizzes(db, target_count=target_count)
        
        logger.info(f"로컬 테스트 완료: {result}")
        return result
        
    except Exception as e:
        logger.error(f"로컬 테스트 실패: {e}")
        raise HTTPException(status_code=500, detail=f"로컬 테스트 실패: {str(e)}")

@router.delete("/quiz/{quiz_id}",
               summary="퀴즈 삭제",
               description="특정 퀴즈를 삭제합니다. (관리자용)")
async def delete_quiz(
    quiz_id: int,
    db: Session = Depends(get_db)
):
    """퀴즈 삭제 (관리자용)"""
    try:
        quiz = db.query(Quiz).filter(Quiz.id == quiz_id).first()
        if not quiz:
            raise HTTPException(status_code=404, detail="퀴즈를 찾을 수 없습니다.")
        
        db.delete(quiz)
        db.commit()
        
        logger.info(f"퀴즈 삭제 완료: ID {quiz_id}")
        return {"message": f"퀴즈 ID {quiz_id}가 성공적으로 삭제되었습니다."}
        
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"퀴즈 삭제 실패 (ID: {quiz_id}): {e}")
        db.rollback()
        raise HTTPException(status_code=500, detail=f"퀴즈 삭제 실패: {str(e)}")

@router.get("/training-data/statistics")
async def get_training_data_stats(
    service: NewsQuizGeneratorService = Depends(get_quiz_service)
):
    """학습 데이터 통계 조회"""
    try:
        stats = service.get_training_data_statistics()
        return {"success": True, "data": stats}
    except Exception as e:
        logger.error(f"학습 데이터 통계 조회 실패: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@router.get("/finetuning/status")
async def get_finetuning_status(
    service: NewsQuizGeneratorService = Depends(get_quiz_service)
):
    """파인튜닝 상태 및 모델 정보 조회"""
    try:
        status = service.get_finetuning_status()
        return {"success": True, "data": status}
    except Exception as e:
        logger.error(f"파인튜닝 상태 조회 실패: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@router.post("/finetuning/trigger")
async def trigger_manual_finetuning(
    service: NewsQuizGeneratorService = Depends(get_quiz_service)
):
    """수동 파인튜닝 트리거"""
    try:
        result = service.manual_finetuning_trigger()
        
        if result["success"]:
            return {
                "success": True, 
                "message": "파인튜닝이 시작되었습니다.",
                "job_id": result.get("job_id"),
                "data": result
            }
        else:
            return {
                "success": False,
                "message": "파인튜닝 시작 실패",
                "error": result.get("error")
            }
    except Exception as e:
        logger.error(f"수동 파인튜닝 실행 실패: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@router.get("/finetuning/job/{job_id}")
async def check_finetuning_job(
    job_id: str,
    service: NewsQuizGeneratorService = Depends(get_quiz_service)
):
    """특정 파인튜닝 작업 상태 확인"""
    try:
        status = service.finetuning_manager.check_finetuning_status(job_id)
        return {"success": True, "data": status}
    except Exception as e:
        logger.error(f"파인튜닝 작업 상태 확인 실패: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@router.post("/finetuning/update-model/{model_name}")
async def update_model(
    model_name: str,
    service: NewsQuizGeneratorService = Depends(get_quiz_service)
):
    """새 모델로 업데이트 (성능 평가 후)"""
    try:
        success = service.finetuning_manager.auto_update_model(model_name)
        
        if success:
            return {
                "success": True,
                "message": f"모델이 {model_name}으로 업데이트되었습니다.",
                "current_model": service.finetuning_manager.current_model
            }
        else:
            return {
                "success": False,
                "message": "모델 성능이 기준에 미달하여 업데이트하지 않았습니다.",
                "current_model": service.finetuning_manager.current_model
            }
    except Exception as e:
        logger.error(f"모델 업데이트 실패: {e}")
        raise HTTPException(status_code=500, detail=str(e))
