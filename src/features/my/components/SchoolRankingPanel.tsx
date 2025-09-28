import { useEffect, useMemo, useRef, useState } from 'react';
import { fetchSchoolRanking } from '../service/api/myApi';
import type { SchoolRankingItem } from '../types/SchoolRanking';

export function SchoolRankingPanel() {
  const [rankings, setRankings] = useState<SchoolRankingItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // ---- 슬라이드 & 펼침 상태 ----
  const [currentIndex, setCurrentIndex] = useState(0);
  const [isPaused, setIsPaused] = useState(false);
  const [expanded, setExpanded] = useState(false); // 펼침/접힘
  const firstItemRef = useRef<HTMLLIElement | null>(null);
  const [itemHeight, setItemHeight] = useState<number>(72);
  const intervalMs = 2500;

  useEffect(() => {
    async function loadRankings() {
      try {
        setLoading(true);
        setError(null);
        const response = await fetchSchoolRanking();
        setRankings(response.data.items || []);
      } catch (err) {
        console.error('Failed to load school rankings:', err);
        setError('학교 순위를 불러오는데 실패했습니다.');
      } finally {
        setLoading(false);
      }
    }
    loadRankings();
  }, []);

  // 정렬(총 세금 내림차순)
  const sortedRankings = useMemo(
    () => [...rankings].sort((a, b) => (b.totalTax ?? 0) - (a.totalTax ?? 0)),
    [rankings],
  );

  // 첫 줄 높이 측정
  useEffect(() => {
    if (firstItemRef.current) {
      const h = Math.ceil(firstItemRef.current.getBoundingClientRect().height);
      if (Number.isFinite(h) && h > 0) setItemHeight(h);
    }
  }, [sortedRankings.length]);

  // 자동 슬라이드 (펼침 시, 혹은 감속 모션 선호 시 멈춤)
  useEffect(() => {
    const prefersReduced = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
    if (prefersReduced || sortedRankings.length <= 1 || expanded) return;
    const id = setInterval(() => {
      if (!isPaused) {
        setCurrentIndex((i) => (i + 1) % sortedRankings.length);
      }
    }, intervalMs);
    return () => clearInterval(id);
  }, [isPaused, sortedRankings.length, expanded]);

  const currentDate = new Date().toLocaleDateString('ko-KR', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
  });

  const rankClass = (i: number) =>
    i === 0 ? 'rank-1' : i === 1 ? 'rank-2' : i === 2 ? 'rank-3' : 'rank-etc';

  const toggleExpand = () => setExpanded((v) => !v);
  const onBadgeKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' || e.key === ' ') {
      e.preventDefault();
      toggleExpand();
    }
  };

  if (loading) {
    return (
      <section className="mx-auto mt-8 w-full max-w-7xl">
        <div className="border-brand-main-200 to-brand-point-50 rounded-2xl border-2 bg-gradient-to-br from-white p-6 shadow-lg">
          <div className="flex h-32 items-center justify-center">
            <div className="text-lg text-gray-500">학교 순위를 불러오는 중...</div>
          </div>
        </div>
      </section>
    );
  }

  if (error) {
    return (
      <section className="mx-auto mt-8 w-full max-w-7xl">
        <div className="rounded-2xl border-2 border-red-200 bg-gradient-to-br from-red-50 to-pink-50 p-6 shadow-lg">
          <div className="flex h-32 items-center justify-center">
            <div className="text-lg text-red-600">{error}</div>
          </div>
        </div>
      </section>
    );
  }

  // 뷰포트 높이: 접힘=한 줄, 펼침=전체 높이
  const viewportHeight = expanded ? itemHeight * sortedRankings.length : itemHeight;

  return (
    <section className="mx-auto mt-8 w-full max-w-7xl">
      <div className="to-brand-point-50 rounded-2xl border-2 border-brand-main-500 bg-gradient-to-br from-white p-6 shadow-lg">
        {/* 헤더 */}
        <div className="mb-6 flex items-center justify-between">
          <h2 className="text-xl font-bold text-gray-800">학교 세금 순위</h2>
          <div className="flex items-center gap-3">
            <button
              type="button"
              className="rounded-full bg-brand-main-500 px-3 py-1 text-sm text-white transition hover:bg-brand-point-500"
              onClick={toggleExpand}
              aria-expanded={expanded}
            >
              {expanded ? '접기' : '펼치기'}
            </button>
            <div className="rounded-full bg-gray-100 px-3 py-1 text-sm text-gray-500">
              기준일: {currentDate}
            </div>
          </div>
        </div>

        {/* 한 줄 슬라이드 / 전체 드롭다운 뷰포트 */}
        {sortedRankings.length > 0 ? (
          <div
            className={`ranking-viewport ${expanded ? 'expanded' : ''}`}
            style={{ height: `${viewportHeight}px` }}
            onMouseEnter={() => !expanded && setIsPaused(true)}
            onMouseLeave={() => !expanded && setIsPaused(false)}
            aria-expanded={expanded}
          >
            <ul
              className="slide-mode"
              style={{
                transform: expanded
                  ? 'translateY(0)'
                  : `translateY(-${currentIndex * itemHeight}px)`,
              }}
            >
              {sortedRankings.map((school, index) => (
                <li
                  key={school.schoolId}
                  className={`ranking-item ${rankClass(index)} ${!expanded && index === currentIndex ? 'is-active' : ''}`}
                  ref={index === 0 ? firstItemRef : undefined}
                  aria-hidden={!expanded && index !== currentIndex}
                >
                  <div className="card-base">
                    <div className="flex items-center gap-6">
                      {/*  등수 배지: 클릭/키보드로 펼침 토글 */}
                      <div
                        className="rank-badge"
                        role="button"
                        tabIndex={0}
                        title={expanded ? '클릭하면 접혀요' : '클릭하면 전체 펼쳐져요'}
                        onClick={toggleExpand}
                        onKeyDown={onBadgeKeyDown}
                        aria-pressed={expanded}
                        aria-label={expanded ? '순위 접기' : '순위 펼치기'}
                      >
                        {index + 1}
                      </div>

                      {/* 학교 정보 */}
                      <div className="min-w-0">
                        <div className="truncate text-lg font-bold text-gray-800">
                          {school.name}
                        </div>
                        <div className="text-sm">
                          <span className="rounded-full bg-black/5 px-2 py-1 text-xs font-medium text-gray-700">
                            {school.city}
                          </span>
                        </div>
                      </div>
                    </div>

                    {/* 총 세금 */}
                    <div className="text-right">
                      <div className="text-lg font-bold text-gray-800">
                        {(school.totalTax ?? 0).toLocaleString()}{' '}
                        <span className="text-gray-500">쌀</span>
                      </div>
                      <div className="text-xs text-gray-500">총 세금</div>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
          </div>
        ) : (
          <div className="flex h-32 items-center justify-center text-gray-500">
            <div className="text-center">
              <div className="mb-2 text-4xl">🏫</div>
              <div>학교 순위 데이터가 없습니다.</div>
            </div>
          </div>
        )}
      </div>

      {/* 내부 CSS: 한 줄 슬라이드 + Top3 강조 + 드롭다운 전환 */}
      <style>{`
        /* ===== 공통 슬라이드 레이아웃 ===== */
        .ranking-viewport {
          position: relative;
          overflow: hidden;
          border-radius: 12px;
          transition: height .35s ease;       /*  펼침/접힘 높이 전환 */
        }
        .ranking-viewport.expanded {
          overflow: auto;                      /* 펼친 상태는 스크롤 가능 */
        }
        .slide-mode {
          margin: 0;
          padding: 0;
          list-style: none;
          will-change: transform;
          transition: transform .6s cubic-bezier(.22, .61, .36, 1);
        }

        .ranking-item {
          position: relative;
          padding: 2px;
          cursor: pointer;
        }
        .ranking-item .card-base {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 16px 24px;
          border-radius: 12px;
          border: 2px solid #bfdbfe; /* 기본(etc) 보더 */
          background: linear-gradient(90deg, #eff6ff 0%, #eef2ff 100%); /* 기본(etc) 배경 */
          box-shadow: 0 4px 16px rgba(0,0,0,.06);
          transition: transform .25s cubic-bezier(.25,.46,.45,.94), box-shadow .25s, background .25s, border-color .25s;
        }
        /* 접힌 상태에서만 hover 살짝 강조 (펼친 상태도 자연스럽게 동작) */
        .ranking-item:hover .card-base {
          transform: translateX(8px) scale(1.02);
          box-shadow: 0 8px 25px rgba(59,130,246,.15);
        }
        .ranking-item:active .card-base {
          transform: translateX(6px) scale(.98);
          transition: transform .1s ease;
        }

        /* 리플 */
        .ranking-item::before {
          content: '';
          position: absolute;
          top: 50%; left: 50%;
          width: 0; height: 0; border-radius: 50%;
          background: rgba(59,130,246,.18);
          transform: translate(-50%,-50%);
          transition: width .4s ease, height .4s ease;
          pointer-events: none;
          z-index: 1;
        }
        .ranking-item:active::before { width: 300px; height: 300px; }

        /* 배지(등수) */
        .rank-badge {
          position: relative;
          width: 40px; height: 40px;
          display: flex; align-items: center; justify-content: center;
          border-radius: 9999px;
          font-weight: 800;
          color: #fff;
          background: linear-gradient(90deg,#3b82f6,#6366f1);
          box-shadow: 0 6px 16px rgba(99,102,241,.25);
          overflow: hidden;
          outline: none;
        }
        .rank-badge:focus { box-shadow: 0 0 0 3px rgba(99,102,241,.35); }
        .rank-badge::after {
          content: '';
          position: absolute; inset: 0;
          background: linear-gradient(120deg, rgba(255,255,255,.25), rgba(255,255,255,0) 40%);
          transform: translateX(-100%);
          animation: shine 3s linear infinite;
        }
        @keyframes shine {
          0% { transform: translateX(-120%); }
          60% { transform: translateX(130%); }
          100% { transform: translateX(130%); }
        }

        /* ===== Top 3 전용 ===== */
        .rank-1 .card-base {
          background: linear-gradient(135deg, #fff7d6 0%, #ffe58f 100%);
          border-color: #f59e0b;
          box-shadow: 0 10px 28px rgba(245,158,11,.25);
        }
        .rank-1 .rank-badge {
          background: linear-gradient(135deg, #f59e0b, #fbbf24);
          box-shadow: 0 8px 26px rgba(245,158,11,.35);
        }
        .rank-1.is-active .card-base { animation: glowGold 1.2s ease-in-out infinite alternate; }
        @keyframes glowGold {
          from { box-shadow: 0 10px 28px rgba(245,158,11,.25); }
          to   { box-shadow: 0 14px 34px rgba(245,158,11,.38); }
        }

        .rank-2 .card-base {
          background: linear-gradient(135deg, #f5f7fa 0%, #e5e7eb 100%);
          border-color: #9ca3af;
          box-shadow: 0 10px 26px rgba(156,163,175,.25);
        }
        .rank-2 .rank-badge {
          background: linear-gradient(135deg, #94a3b8, #cbd5e1);
          box-shadow: 0 8px 24px rgba(148,163,184,.35);
        }
        .rank-2.is-active .card-base { animation: glowSilver 1.2s ease-in-out infinite alternate; }
        @keyframes glowSilver {
          from { box-shadow: 0 10px 26px rgba(156,163,175,.25); }
          to   { box-shadow: 0 14px 32px rgba(156,163,175,.35); }
        }

        .rank-3 .card-base {
          background: linear-gradient(135deg, #fff1e0 0%, #fed7aa 100%);
          border-color: #b45309;
          box-shadow: 0 10px 26px rgba(180,83,9,.22);
        }
        .rank-3 .rank-badge {
          background: linear-gradient(135deg, #b45309, #f59e0b);
          box-shadow: 0 8px 24px rgba(180,83,9,.32);
        }
        .rank-3.is-active .card-base { animation: glowBronze 1.2s ease-in-out infinite alternate; }
        @keyframes glowBronze {
          from { box-shadow: 0 10px 26px rgba(180,83,9,.22); }
          to   { box-shadow: 0 14px 32px rgba(180,83,9,.32); }
        }

        /* 나머지 등수 */
        .rank-etc .card-base {
          background: linear-gradient(90deg, #eff6ff 0%, #eef2ff 100%);
          border-color: #bfdbfe;
        }

        /* 모션 최소화 */
        @media (prefers-reduced-motion: reduce) {
          .slide-mode { transition: none !important; }
          .ranking-item .card-base { transition: none !important; animation: none !important; }
          .rank-badge::after { animation: none !important; }
        }
      `}</style>
    </section>
  );
}
