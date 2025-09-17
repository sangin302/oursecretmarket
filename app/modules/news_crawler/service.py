"""
뉴스 크롤링 비즈니스 로직
RSS 피드 수집, 콘텐츠 추출, 요약, DB 저장 등의 핵심 비즈니스 로직
"""
import time
import logging
import sys
from typing import List, Optional, Dict
from datetime import datetime

import pytz
import feedparser
import requests
from bs4 import BeautifulSoup
import trafilatura
import numpy as np
import kss
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity

from sqlalchemy.orm import Session

from .models import Article
from .schemas import CrawlResponse
from .interfaces import NewsServiceProtocol, NewsCrawlerProtocol
from ...shared.exceptions import CrawlingFailedException, RSSFeedException
from ...core.config import EDUCATIONAL_SUMMARY_PROMPT
from ...shared.services import AIService
from ...shared.services.monitoring_service import monitoring_service, SummaryMetrics, SummaryMethod, SummaryStatus
from ...shared.services.summary_config import config_service

# 설정
KST = pytz.timezone("Asia/Seoul")
FEEDS = [
    ("https://www.sedaily.com/rss/finance", "증권"),
    ("https://www.sedaily.com/rss/realestate", "부동산"),
    ("https://www.sedaily.com/rss/economy", "경제"),
]

# 카테고리 매핑 (한국어 → 영어)
CATEGORY_MAPPING = {
    "증권": "SECURITIES",
    "부동산": "REAL_ESTATES", 
    "경제": "ECONOMIES"
}

logger = logging.getLogger(__name__)

# 한국어 처리: KSS 사용
logger.info("KSS를 한국어 처리기로 사용합니다")


class NewsCrawlerService(NewsServiceProtocol, NewsCrawlerProtocol):
    """뉴스 크롤링 서비스 - 모든 인터페이스 구현"""
    
    def __init__(self):
        self.session = requests.Session()
        self.session.headers.update({
            "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
        })
        self.textrank_success_count = 0
        self.total_summary_count = 0
        self.ai_service = AIService()  # AI 서비스 초기화
    
    def crawl_daily_news(self, db: Session, force: bool = False) -> CrawlResponse:
        """일일 뉴스 크롤링"""
        start_time = time.time()
        new_records = []
        
        # 갯수는 추후 설정으로 변경 가능능
        for feed_url, category in FEEDS:
            items = self._parse_feed_items(feed_url)
            
            # 각 카테고리당 3개씩 처리
            logger.info(f"Feed {category}: {len(items)} items found (processing 3)")
            
            successful_extractions = 0
            for i, item in enumerate(items[:3]):  # 각 카테고리당 3개씩
                url = item["link"]
                logger.info(f"[{category}] Processing {i+1}/3: {url}")
                article_data = self._fetch_article(url, fallback_category=category)
                if article_data:
                    new_records.append(article_data)
                    successful_extractions += 1
                    logger.info(f"[{category}] SUCCESS: Article extracted ({successful_extractions} total)")
                else:
                    logger.warning(f"[{category}] FAILED: Could not extract article from {url}")
            
            logger.info(f"[{category}] Summary: {successful_extractions}/3 articles successfully extracted")
        
        saved_count = self._save_articles(db, new_records)
        duration = time.time() - start_time
        
        # 성공 코드
        # TextRank 성공률 계산
        textrank_success_rate = None
        if self.total_summary_count > 0:
            textrank_success_rate = round(self.textrank_success_count / self.total_summary_count * 100, 2)
        
        return CrawlResponse(
            status="success",
            message=f"Successfully processed {len(new_records)} articles",
            articles_processed=len(new_records),
            articles_saved=saved_count,
            duration=duration,
            textrank_success_rate=textrank_success_rate
        )
    
    def _parse_feed_items(self, feed_url: str) -> List[Dict]:
        """RSS 피드 파싱"""
        try:
            fp = feedparser.parse(feed_url)
            items = []
            
            for entry in fp.entries:
                link = entry.get("link")
                title = entry.get("title")
                
                if not link or not title:
                    continue
                    
                items.append({"link": link, "title": title})
            
            return items
        except Exception as e:
            logger.error(f"Feed parsing error: {e}")
            return []
    
    def _fetch_article(self, url: str, fallback_category: Optional[str] = None) -> Optional[Dict]:
        """개별 기사 추출"""
        try:
            resp = self.session.get(url, timeout=15)
            if resp.status_code != 200:
                return None
            
            html = resp.text
            soup = BeautifulSoup(html, "html.parser")
            
            title = self._extract_title(soup)
            text = self._extract_text(soup)
            image_url = self._extract_image_url(soup, url)
            
            # 제목에서 '| 서울경제' 제거
            if title and "| 서울경제" in title:
                title = title.replace("| 서울경제", "").strip()
            
            # 본문에서 <저작권자> 이후 내용 제거
            if text and "<저작권자>" in text:
                text = text.split("<저작권자>")[0].strip()
            elif text and "저작권자" in text:
                text = text.split("저작권자")[0].strip()
            
            logger.info(f"Processing URL: {url}")
            logger.info(f"Title: {title}")
            logger.info(f"Text length: {len(text) if text else 0}")
            logger.info(f"Image URL: {image_url if image_url else 'No image found'}")
            if text:
                logger.info(f"Text preview: {text[:200]}...")
            else:
                logger.info("Text is None or empty")
            
            if not text or len(text) < 50:
                logger.warning(f"Article skipped - insufficient text: {url} (length: {len(text) if text else 0})")
                return None
            
            # TextRank 요약 생성 (폴백용)
            textrank_summary = self._create_summary(text)
            
            # 최종 DB 저장용 요약 (기본값: TextRank)
            final_summary = textrank_summary
            
            # AI 우선, TextRank 폴백 (ai_preferred 모드)
            if self.ai_service.is_available():
                # 교육용 AI 요약 생성 시도
                try:
                    educational_summary = self.generate_educational_summary(
                        body=text, 
                        summary=textrank_summary, 
                        category=CATEGORY_MAPPING.get(fallback_category, fallback_category)
                    )
                    
                    if educational_summary and educational_summary != textrank_summary:
                        # AI 요약 생성 성공 - DB에 AI 요약 저장
                        final_summary = educational_summary
                        logger.info(f"AI 요약 생성 성공 - DB 저장 예정: {educational_summary[:100]}...")
                    else:
                        # AI 요약 생성 실패 - TextRank 폴백
                        logger.warning("AI 요약 실패, TextRank 요약으로 폴백")
                        
                except Exception as e:
                    # AI 관련 예외들은 로그만 기록하고 크롤링은 계속 진행
                    if "API" in str(e) or "GMS" in str(e):
                        logger.warning(f"AI 서비스 오류 (TextRank 폴백): {e}")
                    else:
                        logger.error(f"교육용 요약 생성 중 예외 발생: {e}")
                    logger.info("TextRank 요약으로 폴백하여 계속 진행합니다.")
            else:
                # AI 서비스 불가 - TextRank 사용
                logger.warning("AI 서비스 사용 불가 - TextRank 요약 사용")
            
            return {
                "news_url": url,
                "title": title[:100] if title else "제목 없음",  # DB 제약에 맞춰 100자 제한
                "body": text,
                "summary": final_summary,  # AI 요약 우선, 실패 시 TextRank 폴백
                "image_url": image_url,  # 추출된 이미지 URL (없으면 None)
                "news_date": datetime.now(KST),
                "category": fallback_category,
            }
            
        except Exception as e:
            logger.error(f"fetch_article error: {e}")
            return None
    
    def _extract_title(self, soup: BeautifulSoup) -> Optional[str]:
        """제목 추출"""
        if soup.title:
            return soup.title.get_text().strip()
        return None
    
    def _create_summary(self, text: str) -> str:
        """TextRank 알고리즘을 사용한 요약 생성"""
        if not text:
            return ""
        
        start_time = time.time()
        self.total_summary_count += 1
        
        try:
            # TextRank 요약 시도
            summary = self._textrank_summary(text)
            duration = time.time() - start_time
            
            if summary:
                self.textrank_success_count += 1
                
                # 모니터링 메트릭 기록
                monitoring_service.record_summary(SummaryMetrics(
                    method=SummaryMethod.TEXTRANK,
                    status=SummaryStatus.SUCCESS,
                    duration=duration,
                    input_length=len(text),
                    output_length=len(summary),
                    category=""
                ))
                
                return summary
        except Exception as e:
            duration = time.time() - start_time
            logger.warning(f"TextRank summarization failed: {e}")
            
            # 실패 메트릭 기록
            monitoring_service.record_summary(SummaryMetrics(
                method=SummaryMethod.TEXTRANK,
                status=SummaryStatus.ERROR,
                duration=duration,
                input_length=len(text),
                output_length=0,
                error_message=str(e)
            ))
        
        # 백업: 기존 방식
        backup_start = time.time()
        backup_summary = self._simple_summary(text)
        backup_duration = time.time() - backup_start
        
        # 백업 요약 메트릭 기록
        monitoring_service.record_summary(SummaryMetrics(
            method=SummaryMethod.SIMPLE,
            status=SummaryStatus.SUCCESS,
            duration=backup_duration,
            input_length=len(text),
            output_length=len(backup_summary),
            category=""
        ))
        
        return backup_summary
    
    def _textrank_summary(self, text: str) -> str:
        """TextRank 알고리즘을 사용한 핵심 문장 추출"""
        # 1. 환경에 따른 한국어 문장 분리
        sentences = self._split_sentences(text)
        
        # 너무 짧은 문장이나 의미없는 문장 필터링
        filtered_sentences = []
        for sentence in sentences:
            sentence = sentence.strip()
            if (len(sentence) > 15 and 
                not sentence.startswith(('※', '▲', '◆', '●', '■')) and
                not any(keyword in sentence for keyword in ['저작권', '무단전재', '재배포금지', '기자'])):
                filtered_sentences.append(sentence)
        
        if len(filtered_sentences) < 2:
            return ""
        
        # 2. TF-IDF 벡터화
        try:
            vectorizer = TfidfVectorizer(
                max_features=1000,
                stop_words=None,  # 한국어 불용어는 따로 처리
                ngram_range=(1, 2)
            )
            tfidf_matrix = vectorizer.fit_transform(filtered_sentences)
        except:
            return ""
        
        # 3. 문장 간 유사도 계산
        similarity_matrix = cosine_similarity(tfidf_matrix)
        
        # 4. PageRank 알고리즘 적용
        scores = self._pagerank(similarity_matrix)
        
        # 5. 점수 순으로 문장 정렬
        ranked_sentences = [(scores[i], i, filtered_sentences[i]) for i in range(len(filtered_sentences))]
        ranked_sentences.sort(reverse=True, key=lambda x: x[0])
        
        # 6. 상위 문장들로 요약 생성 (원문 순서 유지)
        selected_indices = sorted([sent[1] for sent in ranked_sentences[:3]])
        summary_sentences = [filtered_sentences[i] for i in selected_indices]
        
        # 7. 요약 생성 (최대 길이 제한 제거)
        summary = ""
        for sentence in summary_sentences:
            if summary:
                summary += " "
            summary += sentence
        
        # 마침표 추가 (필요시)
        if summary and not summary.endswith(('.', '!', '?')):
            summary += "..."
        
        return summary
    
    def _pagerank(self, similarity_matrix: np.ndarray, damping: float = 0.85, max_iter: int = 100, tol: float = 1e-6) -> np.ndarray:
        """PageRank 알고리즘 구현"""
        n = similarity_matrix.shape[0]
        
        # 자기 자신과의 유사도는 0으로 설정
        np.fill_diagonal(similarity_matrix, 0)
        
        # 행 정규화 (각 행의 합이 1이 되도록)
        row_sums = similarity_matrix.sum(axis=1)
        row_sums[row_sums == 0] = 1  # 0으로 나누기 방지
        similarity_matrix = similarity_matrix / row_sums[:, np.newaxis]
        
        # 초기 점수 설정
        scores = np.ones(n) / n
        
        # PageRank 반복 계산
        for _ in range(max_iter):
            prev_scores = scores.copy()
            scores = (1 - damping) / n + damping * similarity_matrix.T.dot(scores)
            
            # 수렴 확인
            if np.abs(scores - prev_scores).sum() < tol:
                break
        
        return scores
    
    def _simple_summary(self, text: str) -> str:
        """기존 방식의 단순 요약 (백업용)"""
        # 문장 단위로 분리
        sentences = []
        for line in text.split('\n'):
            line = line.strip()
            if line:
                # 마침표, 느낌표, 물음표로 문장 분리
                for sentence in line.replace('!', '.').replace('?', '.').split('.'):
                    sentence = sentence.strip()
                    if len(sentence) > 10:  # 너무 짧은 문장 제외
                        sentences.append(sentence)
        
        # 첫 번째 몇 문장을 조합해서 요약 생성 (최대 길이 제한 제거)
        summary = ""
        for sentence in sentences[:10]:  # 최대 10문장
            if summary:
                summary += ". "
            summary += sentence
        
        # 마침표 추가 (필요시)
        if summary and not summary.endswith('.'):
            summary += "..."
        
        return summary if summary else text
    
    def _split_sentences(self, text: str) -> List[str]:
        """KSS를 사용한 한국어 문장 분리"""
        try:
            return kss.split_sentences(text)
        except Exception as e:
            logger.warning(f"문장 분리 실패, 백업 방식 사용: {e}")
            # 백업: 간단한 정규식 분리
            import re
            sentences = re.split(r'[.!?]\s+', text)
            return [s.strip() for s in sentences if s.strip()]
    
    def generate_educational_summary(self, body: str, summary: str, category: str = "") -> str:
        """AI 기반 교육용 요약 생성"""
        start_time = time.time()
        
        try:
            # 입력 검증
            is_valid, validation_msg = config_service.validate_input(body)
            if not is_valid:
                logger.warning(f"입력 검증 실패: {validation_msg}")
                return summary
            
            # 프롬프트 포맷팅 
            formatted_prompt = EDUCATIONAL_SUMMARY_PROMPT.format(
                CATEGORY=category,
                ARTICLE_BODY=body,
                TEXTRANK_SUMMARY=summary
            )
            
            logger.info(f" 교육용 요약 프롬프트 생성 완료 - 카테고리: {category}")
            logger.info(f" 프롬프트 길이: {len(formatted_prompt)} 문자")
            sys.stdout.flush()  # 프롬프트 생성 로그 즉시 출력
            
            # AI 서비스가 사용 가능한지 확인
            if not self.ai_service.is_available():
                logger.warning("AI 서비스가 사용 불가능합니다. TextRank 요약을 반환합니다.")
                duration = time.time() - start_time
                
                # 서비스 불가 메트릭 기록
                monitoring_service.record_summary(SummaryMetrics(
                    method=SummaryMethod.AI_GPT,
                    status=SummaryStatus.FAILURE,
                    duration=duration,
                    input_length=len(body),
                    output_length=len(summary),
                    category=category,
                    error_message="AI 서비스 사용 불가"
                ))
                
                return summary
            
            # OpenAI GPT 호출
            ai_summary = self.ai_service.generate_educational_summary_sync(formatted_prompt)
            duration = time.time() - start_time
            
            if ai_summary:
                # 출력 검증
                is_valid_output, output_msg = config_service.validate_output(ai_summary, body)
                if not is_valid_output:
                    logger.warning(f"AI 요약 품질 검증 실패: {output_msg}")
                    logger.warning(f"검증 실패한 AI 요약 길이: {len(ai_summary)}자 (원본: {len(body)}자)")
                    logger.warning(f"검증 실패한 AI 요약 내용: {ai_summary}")
                    logger.info("품질 검증 실패로 TextRank 요약으로 폴백합니다")
                    
                    # 품질 실패 메트릭 기록
                    monitoring_service.record_summary(SummaryMetrics(
                        method=SummaryMethod.AI_GPT,
                        status=SummaryStatus.FAILURE,
                        duration=duration,
                        input_length=len(body),
                        output_length=len(ai_summary),
                        category=category,
                        error_message=f"품질 검증 실패: {output_msg}"
                    ))
                    
                    return summary
                
                logger.info(f"AI 교육용 요약 생성 성공 - 카테고리: {category}")
                logger.info(f"AI 요약 길이: {len(ai_summary)}자 (원본: {len(body)}자)")
                logger.info(f"AI 생성 요약 내용: {ai_summary}")
                sys.stdout.flush()  # 성공 로그 즉시 출력
                
                # 성공 메트릭 기록
                monitoring_service.record_summary(SummaryMetrics(
                    method=SummaryMethod.AI_GPT,
                    status=SummaryStatus.SUCCESS,
                    duration=duration,
                    input_length=len(body),
                    output_length=len(ai_summary),
                    category=category
                ))
                
                return ai_summary
            else:
                logger.warning(f"AI 요약 생성 실패 - 카테고리: {category}")
                logger.warning(f"AI 응답이 비어있거나 None입니다. 응답값: {repr(ai_summary)}")
                logger.info(f"TextRank 백업 요약 사용: {summary}")
                logger.info("AI 응답 실패로 TextRank 요약으로 폴백합니다")
                
                # 실패 메트릭 기록
                monitoring_service.record_summary(SummaryMetrics(
                    method=SummaryMethod.AI_GPT,
                    status=SummaryStatus.FAILURE,
                    duration=duration,
                    input_length=len(body),
                    output_length=len(summary),
                    category=category,
                    error_message="AI 응답 없음"
                ))
                
                return summary
            
        except Exception as e:
            duration = time.time() - start_time
            logger.error(f"교육용 요약 생성 중 예외 발생 - 카테고리: {category}")
            logger.error(f"예외 내용: {e}")
            logger.info(f"예외 발생으로 TextRank 백업 요약 사용: {summary}")
            
            # 오류 메트릭 기록
            monitoring_service.record_summary(SummaryMetrics(
                method=SummaryMethod.AI_GPT,
                status=SummaryStatus.ERROR,
                duration=duration,
                input_length=len(body),
                output_length=len(summary),
                category=category,
                error_message=str(e)
            ))
            
            # 백업: 기존 TextRank 요약 반환
            return summary
    
    def _extract_image_url(self, soup: BeautifulSoup, base_url: str) -> Optional[str]:
        """기사 내 첫 번째 이미지 URL 추출"""
        try:
            # 1. 서울경제 특화: figure.art_photo 내부 이미지 (최우선)
            art_photo_imgs = soup.select("figure.art_photo img")
            if art_photo_imgs:
                for img in art_photo_imgs:
                    src = img.get('src') or img.get('data-src') or img.get('data-original')
                    if src and self._is_valid_image_url(src):
                        logger.info(f"서울경제 art_photo에서 이미지 발견: {src}")
                        return self._normalize_image_url(src, base_url)
            
            # 2. 서울경제 특화: p.link_figure 내부 이미지
            link_figure_imgs = soup.select("p.link_figure img")
            if link_figure_imgs:
                for img in link_figure_imgs:
                    src = img.get('src') or img.get('data-src') or img.get('data-original')
                    if src and self._is_valid_image_url(src):
                        logger.info(f"서울경제 link_figure에서 이미지 발견: {src}")
                        return self._normalize_image_url(src, base_url)
            
            # 3. 백업: 전체 페이지에서 첫 번째 유효한 이미지
            all_imgs = soup.find_all('img')
            for img in all_imgs:
                src = img.get('src') or img.get('data-src') or img.get('data-original')
                if src and self._is_valid_image_url(src):
                    logger.info(f"전체 페이지에서 이미지 발견: {src}")
                    return self._normalize_image_url(src, base_url)
                    
            logger.info("기사 이미지를 찾을 수 없음")
            return None
            
        except Exception as e:
            logger.warning(f"이미지 URL 추출 실패: {e}")
            return None
    
    def _is_valid_image_url(self, url: str) -> bool:
        """유효한 이미지 URL인지 확인"""
        if not url or len(url) < 10:
            return False
        
        url_lower = url.lower()
        
        # 서울경제 이미지 서버는 항상 허용
        if 'img.sedaily.com' in url_lower:
            return True
        
        # 광고, 아이콘 등 제외
        exclude_patterns = ['logo', 'icon', 'banner', 'ad', 'sns', 'social', 'btn_']
        if any(pattern in url_lower for pattern in exclude_patterns):
            return False
        
        # 이미지 확장자 또는 경로 확인
        valid_indicators = ['.jpg', '.jpeg', '.png', '.webp', '.gif', '/photo/', '/image/', '/img/']
        return any(indicator in url_lower for indicator in valid_indicators)
    
    def _normalize_image_url(self, url: str, base_url: str) -> str:
        """이미지 URL을 절대 경로로 변환"""
        # 이미 절대 경로인 경우
        if url.startswith(('http://', 'https://')):
            return url
        
        # 서울경제 특화: //img.sedaily.com 형식 처리
        if url.startswith('//'):
            return 'https:' + url
        
        # 상대 경로를 절대 경로로 변환 (거의 사용되지 않음)
        from urllib.parse import urljoin
        return urljoin(base_url, url)
    
    def _extract_text(self, soup: BeautifulSoup) -> Optional[str]:
        """본문 추출 - trafilatura 우선 사용"""
        
        # 1. trafilatura로 먼저 시도 (가장 정확하고 범용적)
        try:
            text = trafilatura.extract(str(soup))
            if text and len(text) >= 100:
                logger.info("Found article body using trafilatura")
                return self._clean_extracted_text(text)
        except Exception as e:
            logger.warning(f"Trafilatura extraction failed: {e}")
        
        # 2. 백업: 노이즈 제거 후 서울경제 전용 CSS 셀렉터
        for sel in [
            "script", "style", "aside", "header", "footer",
            "figure", "figcaption", "nav", "form",
            "[class*='ad']", "[id*='ad']",
            ".rel_news", ".related", ".keyword", ".sns_wrap",
        ]:
            for t in soup.select(sel):
                t.decompose()
        
        # 서울경제 본문 영역 - 실제 테스트된 셀렉터들
        candidates = [
            "div#v-left-scroll-in",           # 가장 자주 쓰임
            "div.article_view",               # 기본 article view
            "div.article_cont",               # article content
            "#contents",                      # 일반적인 contents
            ".view_con", ".art_cont",         # 추가 후보들
        ]
        
        # 각 후보에서 텍스트 추출 시도
        for candidate in candidates:
            cont = soup.select_one(candidate)
            if cont:
                txt = cont.get_text("\n", strip=True)
                if len(txt) >= 200:  # 충분한 길이의 텍스트가 있으면 사용
                    logger.info(f"Found article body using selector: {candidate}")
                    return self._clean_extracted_text(txt)
        
        # 3. 최후 수단: p 태그들에서 추출
        paragraphs = [
            p.get_text(" ", strip=True) 
            for p in soup.select("article p, .article_view p, #contents p, p")
        ]
        text = "\n".join([p for p in paragraphs if p and len(p) > 10])
        
        if text and len(text) >= 100:
            logger.info("Found article body using paragraph extraction")
            return self._clean_extracted_text(text)
        
        logger.warning("All text extraction methods failed")
        return None
    
    def _clean_extracted_text(self, text: str) -> str:
        """추출된 텍스트 정리"""
        if not text:
            return ""
        
        # 라인별로 분리하여 필터링
        lines = [line.strip() for line in text.split('\n') if line.strip()]
        filtered_lines = []
        
        for line in lines:
            # 기본 필터링 조건
            if (len(line) > 10 and 
                not any(keyword in line for keyword in [
                    "여러명에게 보낼", "구독", "뉴스레터", "텔레그램", "팔로우", 
                    "viewer", "본 사이트에 게재되는", "※", "구독취소",
                    "서울경제를 팔로우하세요", "하단의 구독하기"
                ])):
                filtered_lines.append(line)
        
        return "\n".join(filtered_lines[:100])  # 최대 100줄
    
    def _save_articles(self, db: Session, articles_data: List[Dict]) -> int:
        """기사 데이터를 데이터베이스에 저장"""
        if not articles_data:
            return 0
        
        saved_count = 0
        for data in articles_data:
            try:
                # datetime을 naive UTC로 변환
                if data.get("news_date") and data["news_date"].tzinfo:
                    data["news_date"] = data["news_date"].astimezone(pytz.UTC).replace(tzinfo=None)
                
                # 카테고리 한국어 → 영어 변환
                if data.get("category") and data["category"] in CATEGORY_MAPPING:
                    original_category = data["category"]
                    data["category"] = CATEGORY_MAPPING[data["category"]]
                    logger.info(f"카테고리 변환: {original_category} → {data['category']}")
                
                # 중복 체크 (news_url 기준)
                existing = db.query(Article).filter(
                    Article.news_url == data["news_url"]
                ).first()
                
                if not existing:
                    article = Article(**data)
                    db.add(article)
                    db.commit()
                    saved_count += 1
                    logger.info(f"기사 저장 성공: {data['title'][:30]}... (카테고리: {data['category']})")
                
            except Exception as e:
                logger.error(f"Failed to save article: {e}")
                db.rollback()
                continue
        
        return saved_count
    
    # ========== 실제 운영 코드 (추후 활성화 예정) ==========
    # def _get_today_kst_start(self) -> datetime:
    #     """오늘 0시 (KST) 반환"""
    #     now = datetime.now(KST)
    #     return now.replace(hour=0, minute=0, second=0, microsecond=0)
    # 
    # def _get_yesterday_kst_start(self) -> datetime:
    #     """전일 0시 (KST) 반환"""
    #     today_start = self._get_today_kst_start()
    #     return today_start - timedelta(days=1)
    # 
    # def _parse_feed_items_with_date(self, feed_url: str) -> List[Dict]:
    #     """RSS 피드 파싱 (날짜 정보 포함)"""
    #     try:
    #         fp = feedparser.parse(feed_url)
    #         items = []
    #         
    #         for entry in fp.entries:
    #             link = entry.get("link")
    #             title = entry.get("title")
    #             
    #             # 날짜 파싱
    #             tm = entry.get("published_parsed") or entry.get("updated_parsed")
    #             if tm is None:
    #                 dt_str = entry.get("published") or entry.get("updated")
    #                 dt = dateparser.parse(dt_str) if dt_str else None
    #             else:
    #                 dt = datetime(*tm[:6], tzinfo=timezone.utc)
    #             
    #             if not link or not title or not dt:
    #                 continue
    #                 
    #             # KST로 변환
    #             if dt.tzinfo is None:
    #                 dt = dt.replace(tzinfo=timezone.utc)
    #             dt_kst = dt.astimezone(KST)
    #             
    #             items.append({"link": link, "title": title, "dt": dt_kst})
    #         
    #         return items
    #     except Exception as e:
    #         logger.error(f"Feed parsing error: {e}")
    #         return []
