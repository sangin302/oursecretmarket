import { useState, useEffect, useCallback, useRef } from 'react';
import { ChevronLeft, ChevronRight, ExternalLink, Clock } from 'lucide-react';
import type { NewsArticle } from '../types/news.models';
import clsx from 'clsx';
import type { NewsCategory } from '../types/enum/news.category.enum';
import { CATEGORY_BASE_CLASSES } from '../constants/news.constants';

interface NewsCarouselProps {
  articles: NewsArticle[];
  onArticleClick?: (article: NewsArticle) => void;
  autoRotateInterval?: number; // ms
  className?: string;
}

const getCategoryClass = (cat?: NewsCategory | string) => {
  const raw = String(cat || '').toUpperCase();
  const key = raw === 'ALL' ? 'all' : (raw as keyof typeof CATEGORY_BASE_CLASSES);
  return CATEGORY_BASE_CLASSES[key] ?? CATEGORY_BASE_CLASSES.all;
};

export default function NewsCarousel({
  articles,
  onArticleClick,
  autoRotateInterval = 5000,
  className,
}: NewsCarouselProps) {
  const [currentIndex, setCurrentIndex] = useState(0);
  const [isAutoRotating, setIsAutoRotating] = useState(true);

  // 최대 9개까지만 표시
  const displayArticles = articles.slice(0, 9);
  const totalItems = displayArticles.length;

  // 인터벌/타임아웃 ref (누수 방지)
  const intervalRef = useRef<number | null>(null);
  const resumeTimeoutRef = useRef<number | null>(null);

  /** --- 유틸 --- */
  const clearTimers = () => {
    if (intervalRef.current) {
      window.clearInterval(intervalRef.current);
      intervalRef.current = null;
    }
    if (resumeTimeoutRef.current) {
      window.clearTimeout(resumeTimeoutRef.current);
      resumeTimeoutRef.current = null;
    }
  };

  const pauseAuto = useCallback(() => {
    setIsAutoRotating(false);
    clearTimers();
    // 사용자 조작 후 일정 시간 뒤 자동 재개 (인터벌과 동일)
    resumeTimeoutRef.current = window.setTimeout(() => {
      setIsAutoRotating(true);
    }, autoRotateInterval) as unknown as number;
  }, [autoRotateInterval]);

  /** --- 자동 회전: 첫 이동 빠르게 + 인터벌 --- */
  useEffect(() => {
    if (!isAutoRotating || totalItems <= 1) return;

    const tick = () => setCurrentIndex((i) => (i + 1) % totalItems);

    // 첫 회전을 짧게 시작해 "멈춘 느낌" 제거
    const initialKick = window.setTimeout(tick, 300);

    intervalRef.current = window.setInterval(tick, autoRotateInterval) as unknown as number;

    return () => {
      window.clearTimeout(initialKick);
      clearTimers();
    };
  }, [isAutoRotating, totalItems, autoRotateInterval]);

  /** --- 수동 네비게이션 --- */
  const goToPrevious = useCallback(() => {
    if (totalItems <= 1) return;
    pauseAuto();
    setCurrentIndex((prevIndex) => (prevIndex - 1 + totalItems) % totalItems);
  }, [pauseAuto, totalItems]);

  const goToNext = useCallback(() => {
    if (totalItems <= 1) return;
    pauseAuto();
    setCurrentIndex((prevIndex) => (prevIndex + 1) % totalItems);
  }, [pauseAuto, totalItems]);

  const goToSlide = useCallback(
    (index: number) => {
      if (index < 0 || index >= totalItems) return;
      pauseAuto();
      setCurrentIndex(index);
    },
    [pauseAuto, totalItems],
  );

  /** --- articles 변경 시 처음부터 --- */
  useEffect(() => {
    setCurrentIndex(0);
  }, [totalItems]);

  /** --- 다음/이전 이미지 선로딩 --- */
  useEffect(() => {
    if (totalItems <= 1) return;

    const preload = (url?: string | null) => {
      if (!url) return;
      const img = new Image();
      img.decoding = 'async';
      img.loading = 'eager';
      img.src = url;
    };

    const prevIndex = (currentIndex - 1 + totalItems) % totalItems;
    const nextIndex = (currentIndex + 1) % totalItems;

    preload(displayArticles[prevIndex]?.imageUrl as string | undefined);
    preload(displayArticles[nextIndex]?.imageUrl as string | undefined);
  }, [currentIndex, totalItems, displayArticles]);

  // 아이템이 없을 때 처리
  if (totalItems === 0) {
    return (
      <div
        className={clsx('flex h-96 items-center justify-center rounded-lg bg-gray-100', className)}
      >
        <p className="text-gray-500">표시할 뉴스가 없습니다.</p>
      </div>
    );
  }

  /** --- helpers --- */
  const formatTimeAgo = (dateString: string) => {
    const date = new Date(dateString);
    const diff = Math.floor((Date.now() - date.getTime()) / 60000);
    if (diff < 60) return `${diff}분 전`;
    if (diff < 1440) return `${Math.floor(diff / 60)}시간 전`;
    return `${Math.floor(diff / 1440)}일 전`;
  };

  const getCategoryLabel = (category: string) => {
    const labels: Record<string, string> = {
      SECURITIES: '증권',
      REAL_ESTATES: '부동산',
      ECONOMIES: '경제',
    };
    return labels[category] || '뉴스';
  };

  const openArticle = (article: NewsArticle) => {
    if (onArticleClick) {
      onArticleClick(article);
    } else if (article.newsUrl) {
      window.open(article.newsUrl, '_blank', 'noopener,noreferrer');
    }
  };

  /** --- 표시 카드 계산 --- */
  const getVisibleCards = () => {
    const cards = [];
    const prevIndex = (currentIndex - 1 + totalItems) % totalItems;
    const nextIndex = (currentIndex + 1) % totalItems;

    cards.push({ article: displayArticles[prevIndex], position: 'left', index: prevIndex });
    cards.push({ article: displayArticles[currentIndex], position: 'center', index: currentIndex });
    cards.push({ article: displayArticles[nextIndex], position: 'right', index: nextIndex });

    return cards;
  };

  const visibleCards = getVisibleCards();

  return (
    <div className={clsx('relative overflow-hidden rounded-xl bg-white shadow-lg', className)}>
      {/* 헤더 */}
      <div className="flex items-center justify-between border-b bg-brand-main-500 px-6 py-4">
        <h2 className="text-xl font-bold text-white">최신 뉴스</h2>
        <div className="flex items-center gap-2 text-white/80">
          <div className="flex gap-1">
            {displayArticles.map((_, index) => (
              <button
                key={index}
                onClick={() => goToSlide(index)}
                className={clsx(
                  'h-2 w-2 rounded-full transition-all duration-300',
                  index === currentIndex ? 'bg-white' : 'bg-white/50',
                )}
                aria-label={`뉴스 ${index + 1}번으로 이동`}
              />
            ))}
          </div>
        </div>
      </div>

      {/* 캐러셀 영역 */}
      <div className="relative h-96 overflow-hidden bg-gray-50 px-4 py-8">
        <div className="relative flex h-full items-center justify-center">
          {visibleCards.map(({ article, position, index }) => {
            const isCenter = position === 'center';
            const isLeft = position === 'left';
            const isRight = position === 'right';

            return (
              <div
                key={`${index}-${position}`}
                className={clsx(
                  'absolute transition-all duration-500 ease-in-out',
                  isCenter
                    ? 'z-30 scale-100 opacity-100'
                    : 'z-20 scale-75 opacity-60 hover:opacity-80',
                  isLeft
                    ? '-translate-x-40 md:-translate-x-56'
                    : isRight
                      ? 'translate-x-40 md:translate-x-56'
                      : 'translate-x-0',
                )}
                style={{
                  width: isCenter ? 'min(400px, 90vw)' : 'min(320px, 75vw)',
                  height: isCenter ? 'min(320px, 75vw)' : 'min(280px, 65vw)',
                  maxWidth: isCenter ? '400px' : '320px',
                  maxHeight: isCenter ? '320px' : '280px',
                  willChange: 'transform, opacity',
                }}
              >
                <div
                  role="button"
                  tabIndex={0}
                  onClick={() => openArticle(article)}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter' || e.key === ' ') openArticle(article);
                  }}
                  className={clsx(
                    'h-full w-full cursor-pointer overflow-hidden rounded-lg border bg-white shadow-lg transition-all duration-300 hover:shadow-xl',
                    isCenter
                      ? 'border-brand-point-500 shadow-brand-point-500'
                      : 'hover:border-brand-point-200 border-gray-200',
                  )}
                >
                  {/* 이미지 */}
                  <div className={clsx('relative flex-shrink-0', isCenter ? 'h-48' : 'h-40')}>
                    {article.imageUrl ? (
                      <img
                        src={article.imageUrl}
                        alt={article.title}
                        className="h-full w-full object-cover"
                        loading="eager"
                        decoding="async"
                        fetchPriority={isCenter ? 'high' : 'low'}
                      />
                    ) : (
                      <div className="flex h-full items-center justify-center bg-gray-200">
                        <span className="text-gray-400">이미지 없음</span>
                      </div>
                    )}

                    {/* 카테고리 배지 */}
                    <div className="absolute left-3 top-3">
                      <span
                        className={clsx(
                          'inline-flex items-center rounded-full border px-2 py-1',
                          getCategoryClass(article.category),
                          isCenter ? 'text-xs font-semibold' : 'text-xs',
                        )}
                      >
                        {getCategoryLabel(article.category)}
                      </span>
                    </div>

                    {/* 속보 배지 (옵션) */}
                    {(article as any).isBreaking && (
                      <div className="absolute right-3 top-3">
                        <span
                          className={clsx(
                            'rounded-full bg-red-600 px-2 py-1 text-white',
                            isCenter ? 'text-xs font-semibold' : 'text-xs',
                          )}
                        >
                          속보
                        </span>
                      </div>
                    )}
                  </div>

                  {/* 콘텐츠 */}
                  <div className="flex h-full flex-col justify-between p-4">
                    <div>
                      <h3
                        className={clsx(
                          'mb-2 line-clamp-2 font-bold leading-tight text-gray-900',
                          isCenter ? 'text-lg' : 'text-base',
                        )}
                      >
                        {article.title}
                      </h3>
                      {article.summary && isCenter && (
                        <p className="mb-3 line-clamp-2 text-sm text-gray-600">{article.summary}</p>
                      )}
                    </div>

                    <div className="mt-auto">
                      {/* 메타 */}
                      <div className="mb-3 flex items-center justify-between text-xs text-gray-500">
                        <span className="flex items-center gap-1">
                          <Clock className="h-3 w-3" />
                          {formatTimeAgo(article.newsDate)}
                        </span>
                        <span>{(article as any).source || '뉴스'}</span>
                      </div>

                      {/* 읽기 버튼 - 가운데 카드에만 */}
                      {isCenter && (
                        <button
                          onClick={(e) => {
                            e.stopPropagation();
                            openArticle(article);
                          }}
                          className="group flex w-full items-center justify-center gap-2 rounded-lg bg-emerald-500 px-4 py-2 text-sm font-semibold text-white transition-all duration-200 hover:bg-emerald-600 focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:ring-offset-2"
                        >
                          <ExternalLink className="h-4 w-4 transition-transform group-hover:translate-x-0.5" />
                          뉴스 원문 보기
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              </div>
            );
          })}
        </div>

        {/* 네비게이션 버튼 */}
        {totalItems > 1 && (
          <>
            <button
              onClick={goToPrevious}
              className="absolute left-4 top-1/2 z-40 -translate-y-1/2 rounded-full bg-white/90 p-3 shadow-lg transition-all duration-200 hover:bg-white hover:shadow-xl focus:outline-none focus:ring-2 focus:ring-emerald-500"
              aria-label="이전 뉴스"
            >
              <ChevronLeft className="h-6 w-6 text-gray-700" />
            </button>
            <button
              onClick={goToNext}
              className="absolute right-4 top-1/2 z-40 -translate-y-1/2 rounded-full bg-white/90 p-3 shadow-lg transition-all duration-200 hover:bg-white hover:shadow-xl focus:outline-none focus:ring-2 focus:ring-emerald-500"
              aria-label="다음 뉴스"
            >
              <ChevronRight className="h-6 w-6 text-gray-700" />
            </button>
          </>
        )}
      </div>

      {/* 자동 회전 상태 표시 */}
      <div className="flex items-center justify-center bg-gray-50 px-4 py-2">
        {isAutoRotating && totalItems > 1 && (
          <div className="flex items-center gap-2 text-xs text-gray-500">
            <div className="h-2 w-2 animate-pulse rounded-full bg-emerald-500" />
            자동 재생 중 ({currentIndex + 1}/{totalItems})
          </div>
        )}
      </div>
    </div>
  );
}
