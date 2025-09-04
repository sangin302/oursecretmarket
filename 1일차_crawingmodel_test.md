# 뉴스 크롤링 프로젝트

## 1. 어떤 페이지를 선정해야 하는가?

### 기술적 용이성
- **정적 vs 동적 웹사이트**
  - **정적 사이트**: HTML, CSS만으로 구성 → `requests` 같은 라이브러리로 바로 데이터 추출 가능  
  - **동적 사이트**: JavaScript로 콘텐츠 로드 → `Selenium`, `Playwright` 같은 브라우저 자동화 필요  
- **사이트 구조 안정성**: HTML 구조(클래스명, ID 등)가 자주 바뀌는지 확인 필요  
- **데이터 형식**: HTML에 데이터가 깔끔하게 구조화되어 있으면 수집이 용이  

### 법적 및 윤리적 준수
- **robots.txt 확인**: 크롤링 허용/제한 경로 반드시 확인  
- **서비스 이용 약관(ToS)**: 데이터 수집/활용에 대한 조항 준수 필요  
- **서버 부하 고려**: 요청 간 지연(`time.sleep(1)`) 삽입 필수  

### 프로젝트 목표와 데이터 가치
- **데이터 신뢰성**: 출처가 공신력 있는 언론사인지  
- **데이터 양과 갱신 주기**: 충분히 많은 기사 + 지속적 업데이트 여부 확인  

---

## 2. 대상 사이트 분석 — ‘서울경제’

### 기술적 용이성
- **웹사이트 유형**: 일부 동적 요소는 있지만, 기사 목록과 본문은 HTML에 포함 → `requests` 기반 수집 가능  
- **사이트 구조**: URL 패턴(`GC`, `GC01`, `GC03` 등)이 일정하여 순차 크롤링이 용이  

### 법적 및 윤리적 준수
- **robots.txt (2025/08/27 기준)**  
  - `Allow: /` → 기본적으로 크롤링 허용  
  - `Disallow` 경로: `/StockIndex/`, `/StockInfo/`, `/StockNotice/`, `/Stock/`, `/Search/` 등 특정 영역 차단  
- **이용 약관**: 기사 데이터는 저작권 명시 필요, 상업적 무단 전재 금지  
- **서버 부하**: 동시 요청 지양, 크롤링 간격 설정 권장  

### 프로젝트 목표와 데이터 가치
- **데이터 신뢰성**: 서울경제는 공신력 있는 언론사 → 데이터 신뢰도 높음  
- **데이터 양과 갱신 주기**: 기사 업데이트가 실시간으로 이루어짐 → 지속 수집에 적합  

---

## 3. 크롤링 실행

- `requests`, `BeautifulSoup`를 활용하여 기사 제목/본문 수집  
- 실제 크롤링 실행 결과, 뉴스 데이터가 정상적으로 수집됨  


---

## 4. AI 활용 계획

- **텍스트 요약**  
  - AI 모델을 이용해 기사 본문을 2~3줄 요약  
  - 원문과의 일치성을 확인하는 간단 검증 포함  

- **청소년 대상 맞춤 제공**  
  - 요약문을 청소년 눈높이에 맞게 변환 (쉬운 단어, 간단 문장 구조)  
  - 프롬프트 엔지니어링을 통해 "학습용 문제"나 "퀴즈" 형태로도 제공 가능  

예시:  
> 원문 기사: “한국은행, 기준금리 동결 발표…”  
> 청소년 요약: “한국은행이 돈을 빌릴 때 내는 이자를 그대로 유지했어. 물가와 경제 상황을 살펴보고 있어.”  

---

## 5. 참고 자료
- [서울경제 robots.txt](https://www.sedaily.com/robots.txt)  
- [서울경제 사이트맵](https://www.sedaily.com/sitemap-index)  

---

## 6. 사용 코드
```python
# -*- coding: utf-8 -*-
"""
서울경제 경제·금융 섹션 크롤러 (목록 → 기사 본문 추출 → 요약 → SQLite 저장 → 스케줄)
- 목록 URL: 경제 메인/하위 카테고리
- 기사 URL 패턴: /NewsView/{문자숫자}
- 본문 추출: trafilatura 우선, 부족 시 BeautifulSoup 보정
- 발행시각: meta og/article:published_time, JSON-LD(datePublished) 등 시도
- 요약: 선두(Lead-3) 문장 요약
- 스케줄: APScheduler(Asia/Seoul) 하루 여러 번
"""

import os
import re
import json
import time
import hashlib
import sqlite3
import calendar
from datetime import datetime, timezone, timedelta
from urllib.parse import urljoin, urlparse

import requests
from bs4 import BeautifulSoup
from dateutil import parser as dateparser
from apscheduler.schedulers.blocking import BlockingScheduler
from requests.adapters import HTTPAdapter
from urllib3.util.retry import Retry

import trafilatura

# ==========================
# 설정
# ==========================
DB_PATH = os.path.join(os.path.dirname(__file__), "sedaily_econ.db")

# 서울경제 경제·금융 관련 목록 URL
LIST_URLS = [
    "https://www.sedaily.com/v/NewsMain/GC",   # 경제·금융 메인
    "https://www.sedaily.com/NewsList/GC01",   # 경제동향
    "https://www.sedaily.com/NewsList/GC03",   # 정책
]

# 기사 URL 정규식
ARTICLE_URL_REGEX = r"/NewsView/[A-Za-z0-9]+(?:/[A-Za-z0-9]+)?"

# 요청 공통 헤더/재시도 세팅
def make_session():
    s = requests.Session()
    retries = Retry(
        total=5,
        backoff_factor=1.5,
        status_forcelist=[429, 500, 502, 503, 504],
        allowed_methods=["GET", "HEAD"],
        raise_on_status=False,
    )
    s.headers.update({
        "User-Agent": ("Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                       "AppleWebKit/537.36 (KHTML, like Gecko) "
                       "Chrome/120.0.0.0 Safari/537.36"),
        "Accept-Language": "ko,en;q=0.8",
    })
    s.mount("http://", HTTPAdapter(max_retries=retries))
    s.mount("https://", HTTPAdapter(max_retries=retries))
    return s

SESSION = make_session()
KST = timezone(timedelta(hours=9))

# ==========================
# DB
# ==========================
# articles 테이블 없으면 생성 -> 중복 방지 위해서  
def init_db():
    with sqlite3.connect(DB_PATH) as conn:
        cur = conn.cursor()
        cur.execute("""
        CREATE TABLE IF NOT EXISTS articles (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            url TEXT,
            canonical_url TEXT,
            title TEXT,
            published_at TEXT,
            text TEXT,
            summary TEXT,
            hash TEXT,
            status TEXT,
            fetched_at TEXT
        )
        """)
        cur.execute("CREATE UNIQUE INDEX IF NOT EXISTS ux_articles_canonical ON articles(canonical_url)")
        cur.execute("CREATE INDEX IF NOT EXISTS ix_articles_published ON articles(published_at)")
        conn.commit()

def save_article(record: dict):
    """
    record: {
      url, canonical_url, title, published_at (ISO), text, summary, hash, status
    }
    """
    with sqlite3.connect(DB_PATH) as conn:
        cur = conn.cursor()
        cur.execute("""
        INSERT OR IGNORE INTO articles
        (url, canonical_url, title, published_at, text, summary, hash, status, fetched_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """, (
            record.get("url"),
            record.get("canonical_url"),
            record.get("title"),
            record.get("published_at"),
            record.get("text"),
            record.get("summary"),
            record.get("hash"),
            record.get("status", "ok"),
            datetime.now(KST).isoformat(timespec="seconds"),
        ))
        conn.commit()

def article_exists(canonical_url: str) -> bool:
    with sqlite3.connect(DB_PATH) as conn:
        cur = conn.cursor()
        cur.execute("SELECT 1 FROM articles WHERE canonical_url = ? LIMIT 1", (canonical_url,))
        return cur.fetchone() is not None

# ==========================
# 유틸
# ==========================
def normalize_url(u: str, base: str = "https://www.sedaily.com") -> str:
    if not u:
        return u
    if u.startswith("http"):
        return u
    return urljoin(base, u)

def is_article_url(u: str) -> bool:
    try:
        if not u:
            return False
        # sedaily 도메인만
        netloc = urlparse(u).netloc
        if not (netloc.endswith("sedaily.com")):
            return False
        return re.search(ARTICLE_URL_REGEX, u) is not None
    except Exception:
        return False

def url_hash(text: str) -> str:
    return hashlib.sha256(text.encode("utf-8", errors="ignore")).hexdigest()

# ==========================
# 1) 목록 페이지 → 기사 URL 발견
# ==========================
def discover_from_listing(list_url: str) -> list[str]:
    html = SESSION.get(list_url, timeout=20).text
    soup = BeautifulSoup(html, "lxml")
    found = set()
    for a in soup.select("a"):
        href = a.get("href")
        if not href:
            continue
        full = normalize_url(href, base=list_url)
        if is_article_url(full):
            found.add(full)
    return sorted(found)

# ==========================
# 2) 기사 페이지 → canonical/메타데이터/본문 추출
# ==========================
def extract_canonical(soup: BeautifulSoup, url: str) -> str:
    # <link rel="canonical">
    link = soup.find("link", rel=lambda x: x and "canonical" in x.lower())
    if link and link.get("href"):
        return normalize_url(link["href"])
    # og:url
    og = soup.find("meta", property="og:url")
    if og and og.get("content"):
        return normalize_url(og["content"])
    return url

def parse_datetime_str(dt_str: str) -> str | None:
    try:
        dt = dateparser.parse(dt_str)
        if not dt:
            return None
        if not dt.tzinfo:
            dt = dt.replace(tzinfo=KST)
        return dt.astimezone(KST).isoformat(timespec="seconds")
    except Exception:
        return None

def extract_published_at(soup: BeautifulSoup) -> str | None:
    # 1) article:published_time
    meta = soup.find("meta", property=lambda x: x and "article:published_time" in x)
    if meta and meta.get("content"):
        iso = parse_datetime_str(meta["content"])
        if iso:
            return iso
    # 2) name="pubdate", "date"
    for name in ["pubdate", "date", "publishdate"]:
        m = soup.find("meta", attrs={"name": name})
        if m and m.get("content"):
            iso = parse_datetime_str(m["content"])
            if iso:
                return iso
    # 3) time 태그
    t = soup.find("time")
    if t and (t.get("datetime") or t.get_text(strip=True)):
        iso = parse_datetime_str(t.get("datetime") or t.get_text(strip=True))
        if iso:
            return iso
    # 4) JSON-LD
    for s in soup.find_all("script", type="application/ld+json"):
        try:
            data = json.loads(s.string or "{}")
            if isinstance(data, dict):
                if "datePublished" in data:
                    iso = parse_datetime_str(data["datePublished"])
                    if iso:
                        return iso
            elif isinstance(data, list):
                for it in data:
                    if isinstance(it, dict) and "datePublished" in it:
                        iso = parse_datetime_str(it["datePublished"])
                        if iso:
                            return iso
        except Exception:
            continue
    return None

def extract_title(soup: BeautifulSoup) -> str | None:
    # 우선순위: og:title → <h1> → <title>
    og = soup.find("meta", property="og:title")
    if og and og.get("content"):
        return og["content"].strip()
    h1 = soup.find("h1")
    if h1:
        return h1.get_text(" ", strip=True)
    if soup.title:
        return soup.title.get_text(" ", strip=True)
    return None

def extract_text_trafilatura(url: str, html: str | None = None) -> str | None:
    # trafilatura로 최대 회수 시도
    downloaded = trafilatura.fetch_url(url) if html is None else html
    if not downloaded:
        downloaded = html  # 마지막 시도
    if not downloaded:
        return None
    text = trafilatura.extract(
        downloaded,
        include_comments=False,
        include_images=False,
        include_tables=False,
        include_formatting=False,
        favor_recall=True,
        with_metadata=False,
        url=url,
    )
    return text.strip() if text else None

def extract_text_bs(soup: BeautifulSoup) -> str:
    # 불필요 요소 제거(광고/연관기사/캡션 등 휴리스틱)
    for sel in [
        "script", "style", "aside", "header", "footer",
        "[class*='ad']", "[id*='ad']",
        ".rel_news", ".related", ".keyword", ".sns_wrap",
        "figure", "figcaption",
    ]:
        for t in soup.select(sel):
            t.decompose()

    # 본문 후보 컨테이너(서울경제에서 자주 보이는 형태 + 백업)
    candidates = [
        "#v-left-scroll-in .v-article",
        ".article_view",
        "article",
        "#contents",
        ".view_con", ".article", ".art_cont"
    ]
    for c in candidates:
        cont = soup.select_one(c)
        if cont:
            text = cont.get_text("\n", strip=True)
            if len(text) >= 200:
                return text
    # fallback: 문단 <p> 모으기
    paragraphs = [p.get_text(" ", strip=True) for p in soup.select("article p, .article_view p, #contents p, p")]
    text = "\n".join([p for p in paragraphs if p])
    return text

def fetch_article_and_extract(url: str) -> dict | None:
    # 페이지 요청
    resp = SESSION.get(url, timeout=25)
    if resp.status_code >= 500:
        # 일시 장애 → 나중에 재시도
        return None
    html = resp.text
    soup = BeautifulSoup(html, "lxml")

    canonical = extract_canonical(soup, url)
    title = extract_title(soup)
    published_at = extract_published_at(soup)

    # 본문: trafilatura → 부족하면 bs 보정
    text = extract_text_trafilatura(url, html=html)
    if not text or len(text) < 200:
        text = extract_text_bs(soup)

    if not text or len(text) < 100:
        # 본문이 너무 짧으면 수집 실패로 간주
        return None

    # 요약: 선두 3문장(간단 요약)
    summary = summarize_lead3(text, max_chars=600)

    record = {
        "url": url,
        "canonical_url": canonical,
        "title": title,
        "published_at": published_at,
        "text": text,
        "summary": summary,
        "hash": url_hash(text),
        "status": "ok",
    }
    return record

# ==========================
# 3) 간단 요약(Lead-3)
# ==========================
import re as _re
_SENT_SPLIT = _re.compile(r"(?<=[\.\?\!])\s+")  # 매우 단순한 문장 분리

def summarize_lead3(text: str, max_chars: int = 600) -> str:
    # 앞에서부터 3문장(또는 600자) 정도
    text = _re.sub(r"\s+", " ", text).strip()
    sents = _SENT_SPLIT.split(text)
    summary = " ".join(sents[:3]).strip()
    if len(summary) > max_chars:
        summary = summary[:max_chars].rstrip() + "…"
    return summary

# ==========================
# 4) 파이프라인
# ==========================
def run_once():
    print(f"[RUN] {datetime.now(KST).isoformat(timespec='seconds')}")
    total_found = 0
    total_saved = 0

    for list_url in LIST_URLS:
        try:
            urls = discover_from_listing(list_url)
        except Exception as e:
            print(f"[DISCOVER ERR] {list_url}: {e}")
            continue

        total_found += len(urls)
        print(f" - {list_url}: 발견 {len(urls)}건")

        for u in urls:
            try:
                # 정규화
                u = normalize_url(u)
                # 한 번 열어서 canonical 판단 (중복 방지)
                resp = SESSION.get(u, timeout=20)
                soup = BeautifulSoup(resp.text, "lxml")
                canonical = extract_canonical(soup, u)

                if article_exists(canonical):
                    # 이미 저장된 기사
                    continue

                # 추출
                record = fetch_article_and_extract(u)
                if not record:
                    continue

                # canonical 재확인(추출 단계에서도 soup 사용했을 수 있으므로)
                record["canonical_url"] = canonical

                # 저장
                save_article(record)
                total_saved += 1
                time.sleep(0.5)  # 매너 딜레이
            except Exception as e:
                print(f"[ARTICLE ERR] {u}: {e}")
                continue

    print(f"[DONE] 목록에서 {total_found}건 확인, 신규 저장 {total_saved}건")

# ==========================
# 5) 스케줄러
# ==========================
def schedule_jobs():
    sch = BlockingScheduler(timezone="Asia/Seoul")
    # 매일 07:00, 12:00, 17:00 실행 (원하면 수정)
    sch.add_job(run_once, "cron", hour="7,12,17", minute=0)
    print("[SCHED] Jobs registered: 07:00 / 12:00 / 17:00 KST")
    sch.start()

# ==========================
# main
# ==========================
if __name__ == "__main__":
    init_db()
    # 1) 지금 즉시 1회 실행
    run_once()
    # 2) 주석 해제하면 상시 스케줄링
    # schedule_jobs()
```