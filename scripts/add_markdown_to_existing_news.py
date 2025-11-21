"""
기존 뉴스 데이터에 markdown 강조를 추가하는 스크립트
quizzes 테이블에서 참조되는 뉴스의 요약(summary)과 본문(body)에 markdown 강조를 추가합니다.
"""
import sys
import os
import time
import logging
from typing import Optional

# 프로젝트 루트 경로를 sys.path에 추가
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

from sqlalchemy.orm import Session
from app.core.database import SessionLocal
from app.modules.news_crawler.models import Article
from app.modules.quiz_generator.models import Quiz
from app.shared.services.ai_service import AIService

# 로깅 설정
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

# Markdown 강조 추가 프롬프트
MARKDOWN_ENHANCEMENT_PROMPT = """
다음 뉴스 요약 텍스트에 Markdown 강조 표시를 추가해주세요.

원본 텍스트:
{original_text}

요구사항:
1. 중요한 경제 용어나 개념은 **굵게** 표시 (예: **법인세**, **기준금리**, **환율**)
2. 핵심 수치나 통계는 **굵게** 표시 (예: **2.7조원**, **10% 증가**)
3. 기업명이나 기관명은 강조하지 않음 (일반 텍스트로 표시)
4. 과도한 강조는 피하고, 문단당 2-3개의 핵심 키워드만 강조
5. 원본 텍스트의 내용은 변경하지 말고, Markdown 강조만 추가할 것
6. 텍스트의 문단 구조와 줄바꿈은 그대로 유지할 것

출력 형식:
Markdown 강조가 추가된 텍스트만 출력하세요. 다른 설명이나 주석은 포함하지 마세요.
"""

class NewsMarkdownEnhancer:
    """뉴스 데이터에 markdown 강조를 추가하는 클래스"""

    def __init__(self):
        self.ai_service = AIService()

    def enhance_text_with_markdown(self, text: str) -> Optional[str]:
        """텍스트에 markdown 강조 추가"""
        try:
            if not self.ai_service.is_available():
                logger.error("AI 서비스를 사용할 수 없습니다.")
                return None

            # 프롬프트 포맷팅
            formatted_prompt = MARKDOWN_ENHANCEMENT_PROMPT.format(original_text=text)

            # AI 서비스 호출
            enhanced_text = self.ai_service.generate_educational_summary_sync(formatted_prompt)

            if enhanced_text and enhanced_text.strip():
                logger.info("Markdown 강조 추가 성공")
                return enhanced_text.strip()
            else:
                logger.warning("AI 응답이 비어있습니다.")
                return None

        except Exception as e:
            logger.error(f"Markdown 강조 추가 실패: {e}")
            return None

    def process_news_with_quizzes(self, db: Session, limit: Optional[int] = None, dry_run: bool = False):
        """퀴즈가 있는 뉴스 데이터 처리"""
        try:
            # quizzes 테이블에서 참조되는 뉴스 ID 조회
            quiz_news_ids = db.query(Quiz.news_id).distinct().all()
            news_ids = [nid[0] for nid in quiz_news_ids]

            logger.info(f"퀴즈가 있는 뉴스 {len(news_ids)}개 발견")

            if limit:
                news_ids = news_ids[:limit]
                logger.info(f"처리 제한: {limit}개")

            # 해당 뉴스 데이터 조회
            news_records = db.query(Article).filter(Article.id.in_(news_ids)).all()

            processed_count = 0
            success_count = 0

            for news in news_records:
                logger.info(f"\n{'='*60}")
                logger.info(f"뉴스 처리 중: ID={news.id}, 제목={news.title[:50]}...")

                updated = False

                # summary에 markdown 강조 추가
                if news.summary and '**' not in news.summary:
                    logger.info("요약에 markdown 강조 추가 중...")
                    enhanced_summary = self.enhance_text_with_markdown(news.summary)

                    if enhanced_summary:
                        logger.info(f"원본 요약: {news.summary[:100]}...")
                        logger.info(f"강조 추가: {enhanced_summary[:100]}...")

                        if not dry_run:
                            news.summary = enhanced_summary
                            updated = True
                        else:
                            logger.info("[DRY RUN] 실제 업데이트는 하지 않음")

                    time.sleep(1)  # API 호출 간격
                else:
                    logger.info("요약에 이미 markdown이 있거나 비어있음 - 건너뜀")

                # body에 markdown 강조 추가 (선택적)
                # 본문이 너무 길 수 있으므로 기본적으로는 건너뜀
                # 필요시 아래 주석 해제
                # if news.body and '**' not in news.body[:500]:
                #     logger.info("본문에 markdown 강조 추가 중...")
                #     enhanced_body = self.enhance_text_with_markdown(news.body[:2000])
                #     if enhanced_body and not dry_run:
                #         news.body = enhanced_body + news.body[2000:]
                #         updated = True
                #     time.sleep(1)

                if updated:
                    db.commit()
                    success_count += 1
                    logger.info(f"✅ 뉴스 ID {news.id} 업데이트 완료")

                processed_count += 1
                logger.info(f"진행률: {processed_count}/{len(news_records)}")

            logger.info(f"\n{'='*60}")
            logger.info(f"처리 완료: 총 {processed_count}개 처리, {success_count}개 업데이트 성공")

        except Exception as e:
            logger.error(f"뉴스 처리 중 오류 발생: {e}")
            db.rollback()


def main():
    """메인 함수"""
    import argparse

    parser = argparse.ArgumentParser(description='기존 뉴스에 markdown 강조 추가')
    parser.add_argument('--limit', type=int, default=None, help='처리할 뉴스 개수 제한')
    parser.add_argument('--dry-run', action='store_true', help='실제 업데이트 없이 테스트만 수행')
    args = parser.parse_args()

    logger.info("="*60)
    logger.info("기존 뉴스에 Markdown 강조 추가 스크립트 시작")
    logger.info("="*60)

    if args.dry_run:
        logger.info("⚠️ DRY RUN 모드: 실제 DB 업데이트는 하지 않습니다.")

    # DB 세션 생성
    db = SessionLocal()

    try:
        enhancer = NewsMarkdownEnhancer()
        enhancer.process_news_with_quizzes(db, limit=args.limit, dry_run=args.dry_run)
    finally:
        db.close()

    logger.info("="*60)
    logger.info("스크립트 종료")
    logger.info("="*60)


if __name__ == "__main__":
    main()