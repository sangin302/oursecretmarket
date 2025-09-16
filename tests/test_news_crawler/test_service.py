"""
뉴스 크롤링 서비스 테스트
RSS 피드 수집, 콘텐츠 추출, 요약 기능의 단위 테스트
"""
import pytest
from unittest.mock import Mock, patch, MagicMock
from datetime import datetime
import pytz

from app.modules.news_crawler.service import NewsCrawlerService
from app.modules.news_crawler.models import Article


@pytest.fixture
def crawler_service():
    """크롤러 서비스 fixture"""
    return NewsCrawlerService()


@pytest.fixture
def mock_db():
    """Mock 데이터베이스 세션"""
    db = Mock()
    db.query.return_value.filter.return_value.first.return_value = None
    db.add = Mock()
    db.commit = Mock()
    db.rollback = Mock()
    return db


@pytest.fixture
def sample_feed_data():
    """샘플 RSS 피드 데이터"""
    return {
        'entries': [
            {
                'link': 'https://example.com/news/1',
                'title': '테스트 뉴스 제목 1',
                'published_parsed': (2024, 1, 15, 10, 30, 0, 0, 0, 0)
            },
            {
                'link': 'https://example.com/news/2', 
                'title': '테스트 뉴스 제목 2',
                'published_parsed': (2024, 1, 15, 11, 0, 0, 0, 0, 0)
            }
        ]
    }


class TestNewsCrawlerService:
    """뉴스 크롤러 서비스 테스트"""
    
    def test_init(self, crawler_service):
        """서비스 초기화 테스트"""
        assert crawler_service is not None
        assert crawler_service.session is not None
    
    @patch('app.modules.news_crawler.service.feedparser.parse')
    def test_parse_feed_items(self, mock_feedparser, crawler_service, sample_feed_data):
        """RSS 피드 파싱 테스트"""
        # Mock 객체 생성 (feedparser.FeedParserDict와 같은 구조)
        mock_feed = Mock()
        mock_feed.entries = sample_feed_data['entries']
        mock_feedparser.return_value = mock_feed
        
        items = crawler_service._parse_feed_items('https://test.com/rss')
        
        assert len(items) == 2
        assert items[0]['link'] == 'https://example.com/news/1'
        assert items[0]['title'] == '테스트 뉴스 제목 1'
    
    @patch('app.modules.news_crawler.service.requests.Session.get')
    @patch('app.modules.news_crawler.service.config_service')
    def test_fetch_article_success_ai_preferred(self, mock_config_service, mock_get, crawler_service):
        """기사 추출 성공 테스트 (AI_PREFERRED 모드)"""
        # Mock 설정 서비스 - ai_preferred 모드
        mock_config = Mock()
        mock_config.mode = "ai_preferred"
        mock_config_service.get_config.return_value = mock_config
        
        # Mock HTTP 응답
        mock_response = Mock()
        mock_response.status_code = 200
        mock_response.text = '''
        <html>
            <head><title>삼성전자 실적 발표</title></head>
            <body>
                <p>삼성전자가 3분기 실적을 발표했다. 매출은 67조원으로 전년 동기 대비 7% 증가했다.</p>
                <p>영업이익은 10조원을 기록했으며, 반도체 부문의 회복세가 주요 요인으로 분석된다.</p>
            </body>
        </html>
        '''
        mock_get.return_value = mock_response
        
        # AI 서비스 Mock - 성공적인 AI 요약 생성
        crawler_service.ai_service.is_available.return_value = True
        crawler_service.generate_educational_summary = Mock(
            return_value="삼성전자가 3분기에 매출 67조원을 달성했습니다. 이는 전년 대비 7% 증가한 수치로, 반도체 시장 회복이 주요 원인입니다."
        )
        
        result = crawler_service._fetch_article('https://test.com/news/1', '증권')
        
        assert result is not None
        assert result['title'] == '삼성전자 실적 발표'
        assert result['news_url'] == 'https://test.com/news/1'
        assert result['category'] == '증권'
        # AI 요약이 DB 저장용으로 사용되는지 확인
        assert "삼성전자가 3분기에 매출 67조원" in result['summary']
    
    @patch('app.modules.news_crawler.service.requests.Session.get')
    def test_fetch_article_ai_service_unavailable(self, mock_get, crawler_service):
        """AI 서비스 불가 시 TextRank 폴백 테스트"""
        # Mock HTTP 응답
        mock_response = Mock()
        mock_response.status_code = 200
        mock_response.text = '''
        <html>
            <head><title>AI 불가 테스트</title></head>
            <body>
                <p>AI 서비스가 불가능할 때 TextRank 폴백 테스트입니다.</p>
                <p>안정적인 요약 서비스를 위한 폴백 메커니즘입니다.</p>
            </body>
        </html>
        '''
        mock_get.return_value = mock_response
        
        # AI 서비스 불가 상태
        crawler_service.ai_service.is_available.return_value = False
        
        result = crawler_service._fetch_article('https://test.com/news/1', '경제')
        
        # AI 불가 시에도 TextRank로 요약이 생성되어야 함
        assert result is not None
        assert result['title'] == 'AI 불가 테스트'
        assert result['summary'] is not None
        assert len(result['summary']) > 0
    
    def test_save_articles_success(self, crawler_service, mock_db):
        """기사 저장 성공 테스트"""
        articles_data = [
            {
                'news_url': 'https://test.com/1',
                'title': '테스트 제목',
                'body': '테스트 본문',
                'summary': '테스트 요약',
                'news_date': datetime.now(pytz.UTC).replace(tzinfo=None),
                'category': '증권',
            }
        ]
        
        saved_count = crawler_service._save_articles(mock_db, articles_data)
        
        assert saved_count == 1
        mock_db.add.assert_called_once()
        mock_db.commit.assert_called_once()
    
    def test_textrank_summary_success(self, crawler_service):
        """TextRank 요약 성공 테스트"""
        # 충분한 길이의 한국어 텍스트
        text = """
        삼성전자가 새로운 반도체 기술을 발표했다. 이 기술은 기존 대비 30% 향상된 성능을 보인다.
        회사 관계자는 이번 기술이 AI 시대에 맞는 혁신적인 솔루션이라고 설명했다.
        전문가들은 이 기술이 글로벌 반도체 시장에서 경쟁력을 크게 높일 것으로 전망한다고 밝혔다.
        삼성전자는 내년부터 본격적인 양산에 들어갈 계획이라고 발표했다.
        """
        
        summary = crawler_service._textrank_summary(text.strip())
        
        assert summary is not None
        assert len(summary) > 0
        assert len(summary) <= 100  # 100자 제한
        assert "삼성전자" in summary or "반도체" in summary  # 핵심 키워드 포함
    
    def test_textrank_summary_short_text(self, crawler_service):
        """TextRank 요약 - 짧은 텍스트 테스트"""
        short_text = "짧은 텍스트입니다."
        
        summary = crawler_service._textrank_summary(short_text)
        
        # 짧은 텍스트는 빈 문자열 반환
        assert summary == ""
    
    def test_simple_summary_fallback(self, crawler_service):
        """기존 방식 요약 백업 테스트"""
        text = "이것은 테스트 문장입니다. 두 번째 문장입니다. 세 번째 문장입니다."
        
        summary = crawler_service._simple_summary(text)
        
        assert summary is not None
        assert len(summary) > 0
        assert "테스트 문장" in summary
    
    def test_create_summary_with_textrank_fallback(self, crawler_service):
        """요약 생성 - TextRank 실패 시 백업 방식 사용 테스트"""
        # 정상적인 텍스트로 TextRank 시도
        normal_text = """
        경제 뉴스입니다. 오늘 주식시장이 상승했습니다. 
        투자자들은 긍정적인 반응을 보이고 있습니다.
        전문가들은 지속적인 상승세를 예상한다고 밝혔습니다.
        """
        
        summary = crawler_service._create_summary(normal_text.strip())
        
        assert summary is not None
        assert len(summary) > 0
        assert len(summary) <= 100
    
    def test_textrank_success_rate_tracking(self, crawler_service):
        """TextRank 성공률 추적 테스트"""
        # 초기 상태 확인
        assert crawler_service.textrank_success_count == 0
        assert crawler_service.total_summary_count == 0
        
        # 요약 실행
        text = "테스트 텍스트입니다. 충분한 길이의 텍스트로 만들어 보겠습니다. 여러 문장이 필요합니다."
        crawler_service._create_summary(text)
        
        # 카운터 증가 확인
        assert crawler_service.total_summary_count == 1