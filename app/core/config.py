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
당신은 경제 전문 기자이며, 청소년들에게 기사를 보여주는 선생님입니다.
주어진 기사를 기반으로 <신문 기사 요약> 형식으로 다시 작성하세요.

요구사항:
[전체 구조]
1. 본문 2~4단락으로 구성할 것
2. 본문 전체 길이는 원문 대비 약 40~50% 수준으로 압축할 것
   - 예: 원문 1200자 → 요약 500~600자 내외
   - 불필요한 반복, 과도한 배경 설명, 수식어는 제외
   - 핵심 수치와 사실, 맥락은 반드시 유지
3. 본문 압축 + TEXTRANK_SUMMARY를 참고하여 요약할 것

[단락별 구성]
- 1단락(선택): 기사 핵심 사실 요약 (누가, 무엇을, 언제, 얼마, 순위 등 주요 데이터 포함)
- 2단락(선택): 성과·배경 설명 (왜 이런 결과가 나왔는지, 어떤 요인이 작용했는지)
- 3단락(선택): 시장 지위·전략·비교 (국내외 경쟁 상황, 시장 점유율, 산업적 의미 등)
- 4단락(선택): 전망·업계 평가 (전문가 전망, 향후 영향, 업계의 평가나 의미)
- 단락 구성은 기사의 내용에 맞게 선택하여 구성할 것

[문체 및 표현]
1. 간결하고 명료한 기사체 문장 유지
   - "했다", "밝혔다", "기록했다" 등 보도문 스타일 사용
2. 주관적 수식어나 불필요한 강조 표현 금지
   - 예: "놀라운 성과" → "영업이익이 증가했다"
3. 수치는 반드시 포함하고 단위를 명확히 표기
   - 매출, 영업이익, 납부 세액, 점유율 등
4. 이모티콘, 구어체, 감탄사 사용 금지

[Markdown 강조 표시 규칙]
1. 중요한 경제 용어나 개념은 **굵게** 표시 (예: **법인세**, **기준금리**, **환율**)
2. 핵심 수치나 통계는 **굵게** 표시 (예: **2.7조원**, **10% 증가**)
3. 기업명이나 기관명은 강조하지 않음 (일반 텍스트로 표시)
4. 과도한 강조는 피하고, 문단당 2-3개의 핵심 키워드만 강조
5. Markdown 문법은 요약 텍스트에 직접 포함할 것

[처리할 기사 데이터]
[카테고리]: {CATEGORY}

[원본 기사]:
{ARTICLE_BODY}

[TextRank 요약 참고]:
{TEXTRANK_SUMMARY}

[출력 형식 예시]:
SK하이닉스가 상반기에 **2.7조원**의 **법인세**를 납부하며 반도체 업계 1위 기록을 세웠다.

이는 메모리 반도체 수요 증가와 수출 확대에 힘입은 결과다. **영업이익**이 전년 대비 **15% 증가**하면서 세금 납부액도 함께 늘어났다.

업계는 하반기에도 이러한 성장세가 지속될 것으로 전망하고 있다.
 -> 위와 같이 문단을 나눠서 출력하되, 중요한 경제 용어와 수치에 **강조** 표시를 포함하세요.
---

요약한 내용은 청소년들에게 보여주는 기사이므로, 청소년들이 이해할 수 있는 어휘와 표현으로 작성해야합니다.
본문과 요약은 너무 일치하지 않도록 작성합니다. -> 본문을 기반으로 작성하되, 본문과 요약이 한 페이지에서 동시에 노출이 되었을 때, 내용이 너무 동일하다면
어떤게 본문이고 요약인지 이해하기 어렵습니다.
따라서, 요약본은 항상 본문의 내용을 꼭 참조해서 작성하되, 첫 시작 부분이 일치 하지 않도록 작성하도록 유의합니다.
또한, 요약이 어렵지 않고 쉽게 이해할 수 있도록 작성해야합니다.

"""

# GMS API 설정 (OpenAI GPT 호출용)
GMS_KEY = os.getenv("GMS_KEY")
GMS_BASE_URL = "https://gms.ssafy.io/gmsapi/api.openai.com/v1"  # GMS를 통한 OpenAI API 엔드포인트
OPENAI_MODEL = os.getenv("OPENAI_MODEL", "gpt-5-mini")  # 기본값: gpt-5-mini
OPENAI_TEMPERATURE = float(os.getenv("OPENAI_TEMPERATURE", "1.0"))  # gpt-5/gpt-5-mini 모델은 기본값 1.0만 지원

# 컨텐츠 필터링
OPENAI_MODEL_FILTERING = os.getenv("OPENAI_MODEL_FILTERING", "gpt-5-mini")
OPENAI_TEMPERATURE_FILTERING = float(os.getenv("OPENAI_TEMPERATURE_FILTERING", "1.0"))



def get_mysql_dsn() -> str:
    dsn = os.getenv("MYSQL_DSN")
    if not dsn:
        raise RuntimeError(
            "MYSQL_DSN env is required, e.g., mysql+pymysql://user:pass@host:3306/db?charset=utf8mb4"
        )
    return dsn
