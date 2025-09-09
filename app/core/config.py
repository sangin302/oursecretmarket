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

def get_mysql_dsn() -> str:
    dsn = os.getenv("MYSQL_DSN")
    if not dsn:
        raise RuntimeError(
            "MYSQL_DSN env is required, e.g., mysql+pymysql://user:pass@host:3306/db?charset=utf8mb4"
        )
    return dsn
