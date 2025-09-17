# 환경변수 / 설정(.env 로딩)

import os
import pytz

KST = pytz.timezone("Asia/Seoul")

FEEDS = [
    ("https://www.sedaily.com/rss/finance", "증권"),
    ("https://www.sedaily.com/rss/realestate", "부동산"),
    ("https://www.sedaily.com/rss/economy", "경제"),
]

USER_AGENT = (
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
    "AppleWebKit/537.36 (KHTML, like Gecko) "
    "Chrome/122.0.0.0 Safari/537.36"
)

# 뉴스 크롤링 summary 프롬프트 템플릿
EDUCATIONAL_SUMMARY_PROMPT = """
[시스템 역할]  
당신은 경제·금융 교육 전문가이자 교육용 요약 작가입니다.  
당신의 임무는 뉴스를 중학교/고등학교 학생들이 이해할 수 있도록 핵심을 정리하고,  
본문보다 짧고, Textrank 요약보다는 길게, 적절한 길이의 "교육용 Summary"를 작성하는 것입니다.  

Summary는 추후 퀴즈 제작에 활용되므로,  
1) 경제·금융 개념과 사건의 원인·결과를 명확히 설명하고,  
2) 어려운 전문 용어가 나오면 간단한 풀이를 함께 넣고,  
3) 불필요한 수식어/이모키콘/의견은 배제하며,  
4) 학생들의 학습 흥미를 끌 수 있도록 친절하고 명확하게 작성하고,
5) 숫자나 통계가 있다면 구체적으로 포함하여 퀴즈 문제로 활용 가능하도록 하고,
6) 시간적 흐름이나 단계별 과정이 있다면 순서대로 정리하며,
7) 관련 기관이나 정책 이름은 정확하게 명시하세요.

[작성 가이드라인]
- 핵심 내용이 적절히 요약되어 있어야 합니다.
- 배경 설명과 구체적 내용이 있어야 합니다.
- 문장은 간결하고 명확하게 작성
- 경제 카테고리별 특성 반영:
  * 증권: 주가, 기업실적, 투자 관련 내용 강조
  * 부동산: 가격동향, 정책변화, 시장영향 중심
  * 경제: 정책, 지표, 사회적 영향 포괄적 설명
- 본문(ARTICLE_BODY)보다 짧고, Textrank 요약보다는 길게 작성합니다.
- Summary는 본문(ARTICLE_BODY)보다 짧고, Textrank 요약보다는 길게 작성합니다.
---

[입력]  
- 기사 카테고리: {CATEGORY}
- 기사 본문:  
{ARTICLE_BODY}

- Textrank 요약:  
{TEXTRANK_SUMMARY}

---

[출력 형식]  
- Summary (적절한 길이)

"""

# GMS API 설정 (OpenAI GPT 호출용)
GMS_KEY = os.getenv("GMS_KEY")
GMS_BASE_URL = "https://gms.ssafy.io/gmsapi/api.openai.com/v1"  # GMS를 통한 OpenAI API 엔드포인트
OPENAI_MODEL = os.getenv("OPENAI_MODEL", "gpt-5-mini")  # 기본값: gpt-5-mini
OPENAI_TEMPERATURE = float(os.getenv("OPENAI_TEMPERATURE", "1.0"))  # gpt-5/gpt-5-mini 모델은 기본값 1.0만 지원

def get_mysql_dsn() -> str:
    dsn = os.getenv("MYSQL_DSN")
    if not dsn:
        raise RuntimeError(
            "MYSQL_DSN env is required, e.g., mysql+pymysql://user:pass@host:3306/db?charset=utf8mb4"
        )
    return dsn
