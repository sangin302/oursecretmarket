"""
퀴즈 생성 AI 비즈니스 로직
AI 모델을 사용한 퀴즈 문제 생성, 답안 검증, 난이도 조절 등의 핵심 로직
"""
import os
import json
import time
import logging
from datetime import datetime, timedelta
from typing import List, Optional, Dict, Any
from dataclasses import dataclass

# SQL 로그 완전 제거
os.environ['SQLALCHEMY_WARN_20'] = '0'
os.environ['SQLALCHEMY_SILENCE_UBER_WARNING'] = '1'
logging.getLogger('sqlalchemy').setLevel(logging.CRITICAL)
logging.getLogger('sqlalchemy.engine').setLevel(logging.CRITICAL)

import openai
from sentence_transformers import SentenceTransformer
import numpy as np
from sqlalchemy.orm import Session
from sqlalchemy import desc, func

from app.modules.quiz_generator.models import Quiz, News  # News는 news_crawler.Article의 alias
from app.modules.quiz_generator.schemas import (
    QuizItem, QualityScore, QuizGenerationResult, QuizTypeEnum
)
from app.modules.quiz_generator.training_data_manager import TrainingDataManager
from app.modules.quiz_generator.finetuning_manager import FineTuningManager
from app.modules.quiz_generator.finetuning_monitor import get_auto_finetuning_system

# 로깅 설정
logger = logging.getLogger(__name__)

@dataclass
class NewsItem:
    """뉴스 아이템 데이터 구조"""
    id: int
    title: str
    summary: str
    news_date: datetime
    category: str = ""

class NewsQuizGeneratorService:
    """뉴스 기반 퀴즈 자동 생성 서비스"""
    
    def __init__(self):
        # OpenAI 설정
        self.client = openai.OpenAI(api_key=os.getenv('OPENAI_API_KEY'))
        
        # 임베딩 모델 초기화 (한 번만 로드)
        self.embedder = None
        self._init_embedder()
        
        # 학습 데이터 매니저 초기화
        self.training_manager = TrainingDataManager()
        
        # 파인튜닝 매니저 초기화
        self.finetuning_manager = FineTuningManager()
        
        # 객관식 퀴즈 생성 프롬프트
        self.multiple_choice_prompt = """
        다음 뉴스 요약을 바탕으로 중고등학생이 경제 개념을 학습할 수 있는 객관식 퀴즈 1개를 생성해주세요.

        참고: 뉴스 요약에는 Markdown 강조 표시(**굵게** 등)가 포함되어 있을 수 있습니다.
        이는 무시하고 텍스트 내용만을 기반으로 퀴즈를 생성하세요.

        뉴스 요약:
        {summary}

        요구사항:
        1. 반드시 뉴스와 연결된 경제 개념(세금, 금리, 물가, 주식, 무역 등)을 문제에 포함시킬 것
        2. 문제 유형은 다양화:
        - 개념 확인형, 사례 적용형, 비교/판단형, 일상 연계형 중 하나를 랜덤하게 선택
        3. 4지선다 객관식 문제
        4. 정답은 뉴스와 관련된 올바른 경제 개념이어야 함
        5. 오답은 관련 있지만 틀린 개념으로 구성
        6. 경제 / 금융을 처음 배우는 학생들이 풀 수 있는 수준의 문제
        7. 난이도: 입문 수준
        8. `explanation`은 "정답 : [정답]" 형식으로 시작하고, 그 다음 줄에 "해설 : [해설 내용]"으로 구성할 것
        해설은 최소 2문장 이상으로 작성하고, "뉴스에 ~~~을 보면 …" 또는 "이 뉴스에서 ~~~한 것은 …" 같은 문구를 포함할 것 (필수는 아님)
        또한, 객관식 답에 대한 용어의 설명이 필요한 경우는 반드시 포함할 것
        9. 단순히 뉴스의 내용을 물어보는 것이 아닌, 특정 경제 용어나 현상, 혹은 경제 사건 등을 문제로 내도록 한다
        10. 문제의 question도 쉽게 구성한다.



        출력 형식 (JSON만 응답, 다른 텍스트 없이):
        {{
            "question": "질문 내용",
            "type": "객관식",
            "answer": "정답",
            "choices": "선택지1,선택지2,선택지3,선택지4",
            "explanation": "정답 : [정답]\n해설 : [뉴스 사건과 경제 개념을 연결해 설명, 최소 2문장 이상]"
        }}

        ---

        ### Few-shot 예시

        뉴스 요약: "SK하이닉스가 상반기에 2.7조원의 법인세를 납부했다."
        출력:
        {{
        "question": "기업이 이익을 얻었을 때 국가에 내는 세금을 무엇이라고 하나요?",
        "type": "객관식",
        "difficulty": 3,
        "answer": "법인세",
        "choices": "법인세,소득세,재산세,관세",
        "explanation": "정답 : 법인세\n해설 : 뉴스에 'SK하이닉스가 2.7조원의 세금을 납부했다'는 내용을 보면, 기업이 이익을 올릴 때 내는 세금임을 알 수 있습니다. 이를 법인세라고 하며, 소득세·재산세 등은 개인이나 자산에 부과되는 세금으로 구분됩니다."
        }}

        뉴스 요약: "한국은행이 기준금리를 동결했다."
        출력:
        {{
        "question": "기준금리가 내려가면 일반적으로 어떤 현상이 일어나나요?",
        "type": "객관식",
        "difficulty": 3,
        "answer": "대출이 늘어나고 소비가 증가한다",
        "choices": "대출이 줄고 소비가 감소한다,대출이 늘어나고 소비가 증가한다,물가가 즉시 하락한다,환율이 항상 상승한다",
        "explanation": "정답 : 대출이 늘어나고 소비가 증가한다\n해설 : 이 뉴스에서 한국은행이 기준금리를 결정하는 장면을 보면, 금리는 경제 전반에 큰 영향을 줍니다. 금리가 내려가면 대출 이자가 줄어 소비가 늘어나고, 이는 경기 활성화로 이어질 수 있습니다."
        }}

        뉴스 요약: "달러 대비 원화 환율이 상승했다."
        출력:
        {{
        "question": "원화 환율 상승은 한국의 어떤 경제 활동에 불리할까요?",
        "type": "객관식",
        "difficulty": 3,
        "answer": "수입",
        "choices": "수입,수출,저축,투자",
        "explanation": "정답 : 수입\n해설 : 뉴스에 '원화 환율이 상승했다'는 내용을 보면, 원화 가치가 달러에 비해 낮아졌다는 뜻입니다. 이 경우 해외에서 물건을 들여올 때 더 많은 돈이 필요하므로 수입 비용이 늘어나 불리해집니다."
        }}


        """

        # 주관식 퀴즈 생성 프롬프트
        self.subjective_prompt = """
다음 뉴스 요약을 바탕으로 중고등학생이 경제 개념을 학습할 수 있는 주관식 퀴즈 1개를 생성해주세요.

참고: 뉴스 요약에는 Markdown 강조 표시(**굵게** 등)가 포함되어 있을 수 있습니다.
이는 무시하고 텍스트 내용만을 기반으로 퀴즈를 생성하세요.

뉴스 요약:
{summary}

요구사항:
1. 서술형 또는 단답형 주관식 문제
2. 정답은 반드시 뉴스 내용에 근거해야 함
3. 정답은 핵심 키워드(단어)로 작성 - 문장은 제외, 정답은 항상 1개의 단어로 작성할 것
4. 경제 / 금융을 처음 배우는 학생들이 풀 수 있는 수준의 문제
5. 난이도: 입문 수준
6. `explanation`은 "정답 : [정답]" 형식으로 시작하고, 그 다음 줄에 "해설 : [해설 내용]"으로 구성할 것
   해설은 최소 2문장 이상으로 작성하고, 뉴스 내부에 내용이 있다면 어느 부분인지 설명해주고, 없다면 맥락을 이어주는 등 뉴스 요약 부분을 사용하도록 권장(필수는 아님)
   또한, 'answer' 답에 대한 용어의 설명이 필요한 경우는 반드시 포함할 것
7. 단순히 뉴스의 내용을 물어보는 것이 아닌, 특정 경제 용어나 현상, 혹은 경제 사건 등을 물어보는 것이 좋음
8. 문제의 question도 쉽게 구성한다.

출력 형식 (JSON만 응답, 다른 텍스트 없이):
{{
    "question": "질문 내용",
    "type": "주관식",
    "answer": "정답 (핵심 키워드나 문장)",
    "explanation": "정답 : [정답]\n해설 : [뉴스 사건과 경제 개념을 연결해 설명, 최소 2문장 이상]"
}}

---

### Few-shot 예시

뉴스 요약: "SK하이닉스가 상반기에 2.7조원의 법인세를 납부했다."
출력:
{{
  "question": "기업이 얻은 이익에 대해 국가에 내는 세금을 무엇이라고 하나요?",
  "type": "주관식",
  "answer": "법인세",
  "explanation": "정답 : 법인세\n해설 : 뉴스에 'SK하이닉스가 2.7조원의 세금을 납부했다'는 내용을 보면, 기업 이익에 부과되는 세금임을 알 수 있습니다. 기업이 얻은 이익에 대해 국가에 내는 세금을 법인세라고 하며, 개인이 내는 소득세와 구분됩니다."
}}

뉴스 요약: "한국은행이 기준금리를 동결했다."
출력:
{{
  "question": "한국은행이 경제에 영향을 주기 위해 조절하는 대표적인 금리는 무엇인가요?",
  "type": "주관식",
  "answer": "기준금리",
  "explanation": "정답 : 기준금리\n해설 : 이 뉴스에서 한국은행이 기준금리를 동결했다고 하므로, 기준금리가 경제정책의 중요한 수단임을 알 수 있습니다. 기준금리는 대출·예금 금리에 영향을 주며, 경기 조절 역할을 합니다."
}}

"""

    def _init_embedder(self):
        """임베딩 모델 초기화 (지연 로딩)"""
        try:
            if self.embedder is None:
                logger.info("임베딩 모델을 로드하는 중...")
                self.embedder = SentenceTransformer('jhgan/ko-sroberta-multitask')
                logger.info("임베딩 모델 로드 완료")
        except Exception as e:
            logger.error(f"임베딩 모델 로드 실패: {e}")
            self.embedder = None

    def fetch_news_for_quiz(self, db: Session, limit: int = 20) -> List[NewsItem]:
        """퀴즈 생성용 뉴스 데이터 가져오기"""
        try:
            # 최근 1주일 뉴스 중에서 퀴즈로 만들어지지 않은 것들 선택
            week_ago = datetime.now() - timedelta(days=7)
            
            # 서브쿼리: 이미 퀴즈가 생성된 뉴스 ID들
            quiz_news_ids = db.query(Quiz.news_id).distinct().subquery()
            
            # 퀴즈가 없는 뉴스들 조회
            news_records = (
                db.query(News)
                .filter(
                    News.news_date >= week_ago,
                    ~News.id.in_(quiz_news_ids),
                    func.length(News.summary) > 100
                )
                .order_by(desc(News.news_date))
                .limit(limit)
                .all()
            )
            
            return [
                NewsItem(
                    id=news.id,
                    title=news.title,
                    summary=news.summary,
                    news_date=news.news_date,
                    category=news.category.value if hasattr(news.category, 'value') else str(news.category)
                )
                for news in news_records
            ]
            
        except Exception as e:
            logger.error(f"뉴스 데이터 조회 실패: {e}")
            return []

    def generate_single_quiz(self, news_item: NewsItem, quiz_type: str) -> Optional[QuizItem]:
        """단일 퀴즈 생성 (객관식 또는 주관식)"""
        try:
            # 퀴즈 타입에 따라 프롬프트 선택
            if quiz_type == "객관식":
                prompt = self.multiple_choice_prompt.format(summary=news_item.summary)
            elif quiz_type == "주관식":
                prompt = self.subjective_prompt.format(summary=news_item.summary)
            else:
                raise ValueError(f"지원하지 않는 퀴즈 타입: {quiz_type}")
            
            response = self.client.chat.completions.create(
                model=self.finetuning_manager.current_model,
                messages=[
                    {"role": "system", "content": "당신은 교육용 퀴즈를 생성하는 전문가입니다. 반드시 유효한 JSON 형식으로만 응답하세요. 다른 설명이나 텍스트는 포함하지 마세요."},
                    {"role": "user", "content": prompt}
                ],
                temperature=0.7,
                max_tokens=1000
            )
            
            # 간단한 JSON 파싱
            content = response.choices[0].message.content.strip()
            
            
            # 코드블록 제거
            if content.startswith("```json"):
                content = content[7:-3].strip()
            elif content.startswith("```"):
                content = content[3:-3].strip()
            
            quiz_data = json.loads(content)
            
            # QuizTypeEnum 설정
            if quiz_type == "객관식":
                quiz_type_enum = QuizTypeEnum.OBJECTIVE
            else:
                quiz_type_enum = QuizTypeEnum.SUBJECTIVE
            
            # QuizItem 객체 생성
            quiz = QuizItem(
                question=quiz_data['question'],
                type=quiz_type_enum,
                difficulty=3,  # 기본값
                answer=quiz_data['answer'],
                choices=quiz_data.get('choices'),  # 주관식의 경우 None
                explanation=quiz_data['explanation'],
                news_id=news_item.id
            )
            
            logger.info(f"{quiz_type} 퀴즈 생성 성공: 뉴스 ID {news_item.id}")
            return quiz
            
        except Exception as e:
            logger.error(f"{quiz_type} 퀴즈 생성 실패 (뉴스 ID: {news_item.id}): {e}")
            return None

    def generate_quizzes_from_news(self, news_item: NewsItem) -> List[QuizItem]:
        """뉴스 하나당 3문제 생성 (객관식 2개 + 주관식 1개)"""
        quizzes = []
        
        # 객관식 2문제 생성
        for i in range(2):
            quiz = self.generate_single_quiz(news_item, "객관식")
            if quiz:
                quizzes.append(quiz)
            time.sleep(0.3)  # API 호출 간격
        
        # 주관식 1문제 생성  
        quiz = self.generate_single_quiz(news_item, "주관식")
        if quiz:
            quizzes.append(quiz)
        
        logger.info(f"뉴스 ID {news_item.id}에서 {len(quizzes)}개 퀴즈 생성")
        return quizzes

    def evaluate_quiz_quality(self, quiz: QuizItem, news_summary: str) -> QualityScore:
        """퀴즈 품질 평가"""
        try:
            # 기본적인 품질 검사
            bloom_score = self._evaluate_bloom_level(quiz.question)
            coverage_score = self._evaluate_coverage(quiz, news_summary)
            distractor_score = self._evaluate_distractors(quiz)
            
            # 총점 계산 (가중평균)
            total_score = (bloom_score * 0.5) + (coverage_score * 0.2) + (distractor_score * 0.3)
            is_qualified = total_score >= 70.0
            
            return QualityScore(
                bloom_score=bloom_score,
                coverage_score=coverage_score,
                distractor_score=distractor_score,
                total_score=total_score,
                is_qualified=is_qualified
            )
            
        except Exception as e:
            logger.error(f"품질 평가 실패: {e}")
            return QualityScore(
                bloom_score=0.0,
                coverage_score=0.0,
                distractor_score=0.0,
                total_score=0.0,
                is_qualified=False
            )

    def _evaluate_bloom_level(self, question: str) -> float:
        """Bloom 분류 수준 평가"""
        # 간단한 키워드 기반 평가
        analyze_keywords = ['분석', '비교', '차이', '원인', '결과', '영향']
        apply_keywords = ['계산', '적용', '사용', '활용']
        remember_keywords = ['무엇', '언제', '어디', '누가']
        
        question_lower = question.lower()
        
        if any(keyword in question_lower for keyword in analyze_keywords):
            return 85.0
        elif any(keyword in question_lower for keyword in apply_keywords):
            return 80.0
        elif any(keyword in question_lower for keyword in remember_keywords):
            return 70.0
        else:
            return 75.0

    def _evaluate_coverage(self, quiz: QuizItem, news_summary: str) -> float:
        """뉴스 요약과 퀴즈 내용 간 연관성 평가"""
        try:
            if self.embedder is None:
                logger.warning("임베딩 모델이 로드되지 않음. 기본 점수 반환")
                return 75.0
                
            # 임베딩 기반 유사도 계산
            if quiz.choices:  # 객관식
                quiz_text = f"{quiz.question} {' '.join(quiz.choices)}"
            else:  # 주관식
                quiz_text = f"{quiz.question} {quiz.answer}"
            
            embeddings = self.embedder.encode([news_summary, quiz_text])
            similarity = np.dot(embeddings[0], embeddings[1]) / (
                np.linalg.norm(embeddings[0]) * np.linalg.norm(embeddings[1])
            )
            
            # 0-1 범위를 0-100 점수로 변환
            coverage_score = max(0, min(100, similarity * 100))
            return coverage_score
            
        except Exception as e:
            logger.error(f"Coverage 평가 실패: {e}")
            return 50.0

    def _evaluate_distractors(self, quiz: QuizItem) -> float:
        """오답 선택지 품질 평가 (객관식만 해당)"""
        try:
            # 주관식의 경우 오답 평가를 건너뛰고 기본 점수 부여
            if not quiz.choices:
                return self._evaluate_subjective_answer_quality(quiz)
            
            # choices가 문자열이므로 JSON 파싱하여 리스트로 변환
            try:
                choices_list = json.loads(quiz.choices)
            except:
                # JSON 파싱 실패시 쉼표로 분리
                choices_list = [c.strip() for c in quiz.choices.split(',')]
            
            if len(choices_list) != 4:
                return 30.0
            
            # 정답 찾기
            correct_answer = quiz.answer
            distractors = [choice for choice in choices_list if choice != correct_answer]
            
            if len(distractors) != 3:
                return 40.0
            
            # 길이 일관성 검사
            length_scores = []
            correct_len = len(correct_answer)
            
            for distractor in distractors:
                dist_len = len(distractor)
                if correct_len > 0:
                    ratio = dist_len / correct_len
                    if 0.5 <= ratio <= 2.0:
                        length_scores.append(20)
                    else:
                        length_scores.append(5)
                else:
                    length_scores.append(10)
            
            # 평균 점수 계산
            avg_score = sum(length_scores) / len(length_scores) if length_scores else 50
            return min(100, avg_score * 4)  # 4배수로 스케일링
            
        except Exception as e:
            logger.error(f"Distractor 평가 실패: {e}")
            return 50.0

    def _evaluate_subjective_answer_quality(self, quiz: QuizItem) -> float:
        """주관식 정답 품질 평가"""
        try:
            answer = quiz.answer.strip()
            
            # 기본 품질 검사
            score = 60.0  # 기본 점수
            
            # 정답 길이 적절성 (3~50자)
            if 3 <= len(answer) <= 50:
                score += 15
            elif len(answer) > 50:
                score += 5
            
            # 의미있는 내용 포함 여부
            if any(char.isalnum() for char in answer):
                score += 15
            
            # 단순 반복이나 무의미한 답변 체크
            if len(set(answer.split())) > 1:  # 서로 다른 단어가 2개 이상
                score += 10
            
            return min(100, score)
            
        except Exception as e:
            logger.error(f"주관식 정답 품질 평가 실패: {e}")
            return 60.0

    def save_quiz_to_db(self, db: Session, quiz: QuizItem, quality_score: QualityScore) -> bool:
        """생성된 퀴즈를 데이터베이스에 저장"""
        try:
            # choices가 이미 문자열이므로 그대로 사용
            choices_json = quiz.choices if quiz.choices else None
            
            # ORM 객체 생성 - difficulty를 ssal로 매핑
            # 객관식: 5000점, 주관식: 10000점으로 설정
            ssal_value = 5000 if quiz.type == QuizTypeEnum.OBJECTIVE else 10000
            
            # 정답 처리 로직
            if quiz.type == QuizTypeEnum.OBJECTIVE:
                # 객관식: 정답 번호 (1-4)로 저장
                if quiz.choices and quiz.answer:
                    # choices가 문자열이므로 JSON 파싱 후 인덱스 찾기
                    try:
                        choices_list = json.loads(quiz.choices)
                        if quiz.answer in choices_list:
                            answer_index = choices_list.index(quiz.answer) + 1  # 1부터 시작
                            final_answer = str(answer_index)
                        else:
                            final_answer = "1"  # 기본값
                    except:
                        final_answer = "1"  # 파싱 실패시 기본값
                else:
                    final_answer = "1"  # 기본값
            else:
                # 주관식: 정답 텍스트 그대로 저장
                final_answer = quiz.answer
            
            # DB에는 enum의 name(OBJECTIVE/SUBJECTIVE)을 저장
            type_name = quiz.type.name  # OBJECTIVE 또는 SUBJECTIVE
            
            db_quiz = Quiz(
                question=quiz.question,
                type=type_name,  # enum name 사용 (OBJECTIVE/SUBJECTIVE)
                ssal=ssal_value,
                answer=final_answer,  # 처리된 정답 사용
                choice_list=choices_json,
                explanation=quiz.explanation,
                news_id=quiz.news_id
            )
            
            db.add(db_quiz)
            db.commit()
            db.refresh(db_quiz)
            
            logger.info(f"{quiz.type.value} 퀴즈 저장 성공: 뉴스 ID {quiz.news_id}, 퀴즈 ID {db_quiz.id}")
            return True
            
        except Exception as e:
            logger.error(f"퀴즈 저장 실패: {e}")
            db.rollback()
            return False

    def generate_daily_quizzes(self, db: Session, target_count: int = 21) -> QuizGenerationResult:
        """일일 퀴즈 생성 작업 (뉴스당 3문제씩)"""
        start_time = time.time()
        
        # target_count를 3으로 나누어서 필요한 뉴스 개수 계산
        target_news_count = max(1, target_count // 3)
        logger.info(f"일일 퀴즈 생성 시작: 뉴스 {target_news_count}개에서 총 {target_news_count * 3}개 퀴즈 생성 목표")
        
        # 뉴스 데이터 가져오기
        news_items = self.fetch_news_for_quiz(db, limit=target_news_count + 5)  # 여유분 확보
        
        if not news_items:
            logger.warning("퀴즈 생성할 뉴스가 없습니다.")
            return QuizGenerationResult(
                generated=0,
                saved=0,
                qualified=0,
                news_processed=0,
                success_rate=0.0,
                processing_time=time.time() - start_time
            )
        
        total_generated = 0
        total_saved = 0
        total_qualified = 0
        news_processed = 0
        
        for news_item in news_items:
            if news_processed >= target_news_count:
                break
                
            logger.info(f"뉴스 처리 중: ID {news_item.id} - {news_item.title[:50]}...")
            news_processed += 1
            
            # 뉴스 하나당 3문제 생성 (객관식 2개 + 주관식 1개)
            quizzes = self.generate_quizzes_from_news(news_item)
            
            for quiz in quizzes:
                total_generated += 1
                
                # 품질 평가
                quality_score = self.evaluate_quiz_quality(quiz, news_item.summary)
                
                # 모든 퀴즈를 학습 데이터로 저장 (성공/실패 무관)
                try:
                    quiz_id = self.training_manager.save_quiz_training_data(
                        quiz=quiz,
                        quality_score=quality_score,
                        news_summary=news_item.summary,
                        news_title=news_item.title
                    )
                    logger.info(f"학습 데이터 저장: {quiz_id} ({quiz.type.value}, 점수: {quality_score.total_score:.1f})")
                except Exception as e:
                    logger.error(f"학습 데이터 저장 실패: {e}")
                
                # 품질 통과한 퀴즈만 서비스 DB에 저장
                if quality_score.is_qualified:
                    total_qualified += 1
                    
                    # 데이터베이스에 저장
                    if self.save_quiz_to_db(db, quiz, quality_score):
                        total_saved += 1
                        logger.info(f"{quiz.type.value} 퀴즈 DB 저장 성공 (품질점수: {quality_score.total_score:.1f})")
                    else:
                        logger.warning(f"{quiz.type.value} 퀴즈 DB 저장 실패")
                else:
                    logger.info(f"⚠️ {quiz.type.value} 퀴즈 품질 미달 (점수: {quality_score.total_score:.1f})")
            
            # 뉴스별 처리 간격
            time.sleep(1.0)
        
        processing_time = time.time() - start_time
        success_rate = (total_saved / total_generated * 100) if total_generated > 0 else 0.0
        
        result = QuizGenerationResult(
            generated=total_generated,
            saved=total_saved,
            qualified=total_qualified,
            news_processed=news_processed,
            success_rate=success_rate,
            processing_time=processing_time
        )
        
        logger.info(f"일일 퀴즈 생성 완료: {result}")
        
        # DPO 쌍 데이터 생성 (오늘 생성된 데이터로)
        try:
            today_str = datetime.now().strftime("%Y%m%d")
            dpo_file = self.training_manager.create_dpo_pairs(today_str)
            if dpo_file:
                logger.info(f"DPO 쌍 데이터 생성 완료: {dpo_file}")
                
                # 자동 파인튜닝 시스템을 통한 트리거
                auto_ft_system = get_auto_finetuning_system()
                trigger_result = auto_ft_system.trigger_finetuning_if_ready(dpo_file)
                
                if trigger_result["triggered"]:
                    logger.info(f"🤖 자동 파인튜닝 시작! Job ID: {trigger_result['job_id']}")
                else:
                    logger.info(f"⏸️ 파인튜닝 미실행: {trigger_result['reason']}")
        except Exception as e:
            logger.error(f"DPO 쌍 생성 실패: {e}")
        
        return result

    def get_recent_quizzes(self, db: Session, limit: int = 10) -> List[Quiz]:
        """최근 생성된 퀴즈 조회"""
        try:
            return (
                db.query(Quiz)
                .order_by(desc(Quiz.created_at))
                .limit(limit)
                .all()
            )
        except Exception as e:
            logger.error(f"최근 퀴즈 조회 실패: {e}")
            return []

    def get_quiz_statistics(self, db: Session) -> Dict:
        """퀴즈 생성 통계 조회"""
        try:
            total_quizzes = db.query(Quiz).count()
            multiple_choice_count = db.query(Quiz).filter(Quiz.type == "OBJECTIVE").count()
            subjective_count = db.query(Quiz).filter(Quiz.type == "SUBJECTIVE").count()
            
            # 오늘 생성된 퀴즈 수
            today = datetime.now().date()
            today_quizzes = db.query(Quiz).filter(
                func.date(Quiz.created_at) == today
            ).count()
            
            return {
                "total_quizzes": total_quizzes,
                "multiple_choice_count": multiple_choice_count,
                "subjective_count": subjective_count,
                "today_quizzes": today_quizzes
            }
        except Exception as e:
            logger.error(f"퀴즈 통계 조회 실패: {e}")
            return {
                "total_quizzes": 0,
                "multiple_choice_count": 0,
                "subjective_count": 0,
                "today_quizzes": 0
            }
    
    def get_training_data_statistics(self) -> Dict:
        """학습 데이터 통계 조회"""
        try:
            return self.training_manager.get_statistics()
        except Exception as e:
            logger.error(f"학습 데이터 통계 조회 실패: {e}")
            return {}
    
    def _should_trigger_finetuning(self, dpo_file_path: str) -> bool:
        """파인튜닝 트리거 조건 확인"""
        try:
            # DPO 파일의 쌍 개수 확인
            with open(dpo_file_path, 'r', encoding='utf-8') as f:
                dpo_count = sum(1 for line in f)
            
            # 최소 10개의 DPO 쌍이 있을 때 파인튜닝 실행
            min_dpo_pairs = 10
            
            if dpo_count >= min_dpo_pairs:
                logger.info(f"파인튜닝 조건 충족: {dpo_count}개 DPO 쌍 (최소: {min_dpo_pairs}개)")
                return True
            else:
                logger.info(f"파인튜닝 조건 미충족: {dpo_count}개 DPO 쌍 (최소: {min_dpo_pairs}개)")
                return False
                
        except Exception as e:
            logger.error(f"파인튜닝 조건 확인 실패: {e}")
            return False
    
    def get_finetuning_status(self) -> Dict[str, Any]:
        """파인튜닝 상태 및 모델 정보 조회"""
        try:
            return {
                "current_model": self.finetuning_manager.current_model,
                "finetuning_history": self.finetuning_manager.get_finetuning_history(),
                "performance_comparison": self.finetuning_manager.get_performance_comparison()
            }
        except Exception as e:
            logger.error(f"파인튜닝 상태 조회 실패: {e}")
            return {
                "current_model": "gpt-4o-mini-2024-07-18",
                "error": str(e)
            }
    
    def manual_finetuning_trigger(self, days: int = 3, min_pairs: int = 30) -> Dict[str, Any]:
        """수동 파인튜닝 실행: 최근 N일 누적 데이터 기준으로 즉시 실행"""
        try:
            result = self.finetuning_manager.run_full_finetuning_pipeline_recent(days=days, min_pairs=min_pairs)
            return result
        except Exception as e:
            logger.error(f"수동 파인튜닝 실행 실패: {e}")
            return {"success": False, "error": str(e)}
