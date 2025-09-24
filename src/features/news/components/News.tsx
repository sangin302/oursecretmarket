import * as React from 'react';
import type { NewsArticle, NewsFilter } from '../types/news.models';
import { NewsFilters } from './NewsFilters';
import { Star, ExternalLink, Clock, TrendingUp } from 'lucide-react';
import { getNewsList, getCategoryNews, getRecentNews } from '../services/news.service';
import { NewsCategory } from '../types/enum/news.category.enum';
import Pagination from '../../../components/blocks/Pagination';
import CalendarSidebarAgenda from './CalendarSidebarAgenda';
import NewsCarousel from './NewsCarousel';

export default function News() {
  const [filter, setFilter] = React.useState<NewsFilter>({ category: NewsCategory.ALL });

  // 날짜 선택 상태 - 기본값: 오늘에서 7일 범위
  const [startDate, setStartDate] = React.useState<string>(() => {
    const today = new Date();
    const sevenDaysAgo = new Date(today);
    sevenDaysAgo.setDate(today.getDate() - 7);
    return sevenDaysAgo.toISOString().split('T')[0];
  });
  const [endDate, setEndDate] = React.useState<string>(() => {
    const today = new Date();
    return today.toISOString().split('T')[0];
  });

  // localStorage 기반 즐겨찾기 상태
  const [localFavoriteIds, setLocalFavoriteIds] = React.useState<string[]>([]);
  React.useEffect(() => {
    const savedFavorites = localStorage.getItem('news-favorites');
    if (savedFavorites) {
      try {
        const parsed = JSON.parse(savedFavorites);
        setLocalFavoriteIds(Array.isArray(parsed) ? parsed : []);
      } catch {
        setLocalFavoriteIds([]);
      }
    }
  }, []);
  const toggleLocalFavorite = (articleId: number) => {
    const idString = articleId.toString();
    const newFavorites = localFavoriteIds.includes(idString)
      ? localFavoriteIds.filter((id) => id !== idString)
      : [...localFavoriteIds, idString];
    setLocalFavoriteIds(newFavorites);
    localStorage.setItem('news-favorites', JSON.stringify(newFavorites));
  };

  // API 데이터 상태
  const [mainNews, setMainNews] = React.useState<NewsArticle[]>([]);
  const [recentNews, setRecentNews] = React.useState<NewsArticle[]>([]); // 최신 뉴스 캐러셀용
  const [recentNewsLoading, setRecentNewsLoading] = React.useState(false);

  // 전체 뉴스 페이지네이션 상태
  const [mainNewsCurrentPage, setMainNewsCurrentPage] = React.useState(1);
  const [mainNewsTotalPages, setMainNewsTotalPages] = React.useState(1);
  const [mainNewsTotalElements, setMainNewsTotalElements] = React.useState(0);
  const [mainNewsLoading, setMainNewsLoading] = React.useState(false);
  const MAIN_NEWS_PAGE_SIZE = 6;

  // ▶ 날짜 클릭 모달 상태
  const [dayModalOpen, setDayModalOpen] = React.useState(false);
  const [, setDayModalDate] = React.useState<string | null>(null);
  const [, setDayModalArticles] = React.useState<NewsArticle[]>([]);
  const [, setDayModalLoading] = React.useState(false);

  // esc로 모달 닫기
  React.useEffect(() => {
    if (!dayModalOpen) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setDayModalOpen(false);
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [dayModalOpen]);

  const openDayModalFor = React.useCallback(
    async (iso: string) => {
      setDayModalOpen(true);
      setDayModalDate(iso);
      setDayModalLoading(true);
      try {
        // 해당 날짜만 조회 (size는 넉넉하게)
        const res = await getNewsList(1, 30, iso, iso);
        const list = Array.isArray(res?.data?.content) ? res.data.content : [];
        setDayModalArticles(list);
      } catch (e) {
        console.error('일자별 뉴스 로드 실패:', e);
        // fallback: 이미 로드된 목록들에서 필터
        const mainList = Array.isArray(mainNews) ? mainNews : [];
        const recentList = Array.isArray(recentNews) ? recentNews : [];
        const fallback = [...mainList, ...recentList].filter((a) => a.newsDate === iso);
        setDayModalArticles(fallback);
      } finally {
        setDayModalLoading(false);
      }
    },
    [mainNews, recentNews],
  );

  // 전체 뉴스 로드 (날짜 및 카테고리 필터 적용)
  const loadMainNews = React.useCallback(
    async (page: number, category?: NewsCategory | 'all', dateStart?: string, dateEnd?: string) => {
      try {
        setMainNewsLoading(true);

        const currentStartDate = dateStart || startDate;
        const currentEndDate = dateEnd || endDate;

        if (!currentStartDate || !currentEndDate) {
          setMainNews([]);
          setMainNewsCurrentPage(page);
          setMainNewsTotalPages(1);
          setMainNewsTotalElements(0);
          return;
        }

        try {
          if (category !== NewsCategory.ALL && category !== 'all') {
            const categoryMap: Record<NewsCategory | 'all', string> = {
              [NewsCategory.SECURITIES]: 'SECURITIES',
              [NewsCategory.REAL_ESTATES]: 'REAL_ESTATES',
              [NewsCategory.ECONOMIES]: 'ECONOMIES',
              [NewsCategory.ALL]: 'all',
              all: 'all',
            };
            const categoryParam = categoryMap[category || NewsCategory.ALL] || 'all';
            const response = await getCategoryNews(
              categoryParam,
              page,
              MAIN_NEWS_PAGE_SIZE,
              currentStartDate,
              currentEndDate,
            );
            // CategoryNewsResponse 구조에 맞춘 업데이트 (NewsListApiResponse와 동일한 구조)
            setMainNews(response.data.content);
            setMainNewsCurrentPage(page);
            setMainNewsTotalPages(response.data.totalPages);
            setMainNewsTotalElements(response.data.totalElements);
          } else {
            const response = await getNewsList(
              page,
              MAIN_NEWS_PAGE_SIZE,
              currentStartDate,
              currentEndDate,
            );
            setMainNews(response.data.content);
            setMainNewsCurrentPage(page);
            setMainNewsTotalPages(response.data.totalPages);
            setMainNewsTotalElements(response.data.totalElements);
          }
        } catch (apiError) {
          console.warn('뉴스 API 호출 실패:', apiError);
          setMainNews([]);
          setMainNewsCurrentPage(page);
          setMainNewsTotalPages(1);
          setMainNewsTotalElements(0);
        }
      } catch (error) {
        console.error('뉴스 로드 실패:', error);
        setMainNews([]);
        setMainNewsTotalPages(1);
        setMainNewsTotalElements(0);
      } finally {
        setMainNewsLoading(false);
      }
    },
    [startDate, endDate],
  );

  // 최신 뉴스 로드 (캐러셀용)
  const loadRecentNews = React.useCallback(async () => {
    try {
      setRecentNewsLoading(true);
      const response = await getRecentNews();
      const list = Array.isArray(response.data?.data) ? response.data.data : [];
      setRecentNews(list.slice(0, 9));
    } catch (error) {
      console.error('최신 뉴스 로드 실패:', error);
      setRecentNews([]);
    } finally {
      setRecentNewsLoading(false);
    }
  }, []);

  // 범위 변경 핸들러
  const handleRangeChange = React.useCallback(
    (startISO: string, endISO: string) => {
      const start = new Date(startISO);
      const end = new Date(endISO);
      const daysDiff = Math.ceil((end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24)) + 1;

      if (daysDiff > 31) {
        alert('선택 가능한 최대 기간은 31일입니다.');
        return;
      }

      setStartDate(startISO);
      setEndDate(endISO);
      void loadMainNews(1, filter.category, startISO, endISO);
    },
    [filter.category, loadMainNews],
  );

  // 초기 데이터 로드
  React.useEffect(() => {
    if (startDate && endDate) {
      void loadMainNews(1, filter.category, startDate, endDate);
    }
    void loadRecentNews();
  }, [loadMainNews, startDate, endDate, loadRecentNews]);

  // 카테고리 변경시 데이터 재로드 (페이지는 1로 리셋)
  React.useEffect(() => {
    if (startDate && endDate) {
      void loadMainNews(1, filter.category, startDate, endDate);
    }
  }, [filter.category, loadMainNews, startDate, endDate]);

  // 외부 뉴스 사이트로 이동
  const handleArticleClick = (article: NewsArticle) => {
    if (article.newsUrl) {
      try {
        window.open(article.newsUrl, '_blank', 'noopener,noreferrer');
      } catch {
        alert('유효하지 않은 뉴스 링크입니다.');
      }
    } else {
      alert('뉴스 링크를 찾을 수 없습니다.');
    }
  };

  // 전체 뉴스 페이지네이션 핸들러
  const handleMainNewsPageChange = React.useCallback(
    (page: number) => {
      if (page < 1 || page > mainNewsTotalPages || page === mainNewsCurrentPage) return;
      void loadMainNews(page, filter.category, startDate, endDate);
    },
    [mainNewsCurrentPage, mainNewsTotalPages, loadMainNews, filter.category, startDate, endDate],
  );
  const handleMainNewsPrevious = React.useCallback(() => {
    if (mainNewsCurrentPage <= 1) return;
    void loadMainNews(mainNewsCurrentPage - 1, filter.category, startDate, endDate);
  }, [mainNewsCurrentPage, loadMainNews, filter.category, startDate, endDate]);
  const handleMainNewsNext = React.useCallback(() => {
    void loadMainNews(mainNewsCurrentPage + 1, filter.category, startDate, endDate);
  }, [mainNewsCurrentPage, loadMainNews, filter.category, startDate, endDate]);

  return (
    <div className="bg-gray-50 pt-[var(--navbar-h,64px)]">
      <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
        {/* 최신 뉴스 캐러셀 */}
        <div className="mb-8">
          {recentNewsLoading ? (
            <div className="flex h-80 items-center justify-center rounded-xl bg-gray-100">
              <div className="text-center">
                <div className="mx-auto h-8 w-8 animate-spin rounded-full border-4 border-emerald-500 border-t-transparent"></div>
                <p className="mt-2 text-gray-500">최신 뉴스 로딩 중...</p>
              </div>
            </div>
          ) : (
            <NewsCarousel
              articles={recentNews}
              onArticleClick={handleArticleClick}
              className="mx-auto max-w-6xl"
            />
          )}
        </div>

        {/* 전체 뉴스 섹션 */}
        <div className="mb-8">
          <div className="mb-4 space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="text-lg font-semibold text-gray-900">전체 뉴스</h2>
              <div className="flex items-center gap-4">
                <div className="text-sm text-gray-500">
                  {startDate === endDate ? startDate : `${startDate} ~ ${endDate}`}
                </div>
                {mainNewsTotalElements > 0 && (
                  <div className="text-sm text-gray-600">
                    총 {mainNewsTotalElements}개 • {mainNewsCurrentPage}/{mainNewsTotalPages} 페이지
                  </div>
                )}
              </div>
            </div>

            <NewsFilters filter={filter} onFilterChange={setFilter} />
          </div>

          {/* 달력과 뉴스 목록을 좌우로 배치*/}
          <div className="grid grid-cols-[360px_minmax(0,1fr)] gap-4">
            {/* 왼쪽: 달력 */}
            <div>
              <CalendarSidebarAgenda
                className="w-full"
                calendarSize="md"
                /* 범위 제어형 props */
                startDateISO={startDate}
                endDateISO={endDate}
                onRangeChange={handleRangeChange}
                weekStartsOn={1}
                /* 날짜 클릭 시 모달 크게 열기 */
                onDateChange={(iso) => {
                  void openDayModalFor(iso);
                }}
                /* 날짜별 뱃지(뉴스 개수) */
                eventsByDate={React.useMemo(() => {
                  const eventCounts: Record<string, number> = {};
                  if (Array.isArray(mainNews)) {
                    mainNews.forEach((article) => {
                      const dateKey = article.newsDate;
                      eventCounts[dateKey] = (eventCounts[dateKey] || 0) + 1;
                    });
                  }
                  if (Array.isArray(recentNews)) {
                    recentNews.forEach((article) => {
                      const dateKey = article.newsDate;
                      eventCounts[dateKey] = (eventCounts[dateKey] || 0) + 1;
                    });
                  }
                  return eventCounts;
                }, [mainNews, recentNews])}
              />
            </div>

            {/* 오른쪽: 뉴스 목록 */}
            <div className="min-w-0">
              {mainNewsLoading && (!Array.isArray(mainNews) || mainNews.length === 0) ? (
                <div className="py-12 text-center text-sm text-gray-500">로딩 중…</div>
              ) : (
                <>
                  <div className="space-y-4">
                    {Array.isArray(mainNews) &&
                      mainNews.map((article) => {
                        const isFavorite = localFavoriteIds.includes(article.id.toString());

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
                          return labels[category] || '기타';
                        };

                        const getCategoryChipClasses = (category: string) => {
                          const colorClasses: Record<string, string> = {
                            SECURITIES: 'bg-emerald-50 text-emerald-700 border-emerald-200',
                            REAL_ESTATES: 'bg-orange-50 text-orange-700 border-orange-200',
                            ECONOMIES: 'bg-blue-50 text-blue-700 border-blue-200',
                          };
                          return `inline-flex items-center rounded-full border px-3 py-1 text-xs font-semibold transition-all ${
                            colorClasses[category] || 'bg-gray-100 text-gray-700 border-gray-200'
                          }`;
                        };

                        return (
                          <div
                            key={article.id}
                            className={`overflow-hidden rounded-lg border transition-all duration-200 hover:shadow-md ${
                              isFavorite
                                ? 'border-brand-main-300 bg-brand-main-50'
                                : 'border-gray-200 bg-white'
                            }`}
                          >
                            <div className="p-3">
                              <div className="flex items-center gap-3">
                                {/* 이미지 */}
                                <div className="relative grid h-20 w-24 flex-shrink-0 place-items-center self-center overflow-hidden rounded-md bg-gray-100">
                                  {article.imageUrl ? (
                                    <img
                                      src={article.imageUrl}
                                      alt={article.title}
                                      className="h-full w-full object-cover object-center"
                                    />
                                  ) : (
                                    <span className="text-xs font-medium text-gray-400">
                                      이미지 없음
                                    </span>
                                  )}
                                </div>

                                {/* 컨텐츠 */}
                                <div className="min-w-0 flex-1 space-y-2">
                                  <div className="flex items-center gap-2">
                                    <span className={getCategoryChipClasses(article.category)}>
                                      {getCategoryLabel(article.category)}
                                    </span>
                                    {article.isBreaking && (
                                      <span className="inline-flex items-center rounded-full bg-red-600 px-2 py-0.5 text-xs font-semibold text-white">
                                        속보
                                      </span>
                                    )}
                                    {article.isCrucial && (
                                      <span className="inline-flex items-center gap-1 rounded-full bg-amber-500 px-2 py-0.5 text-xs font-semibold text-white">
                                        <TrendingUp className="h-3 w-3" /> 주요
                                      </span>
                                    )}
                                  </div>

                                  <div className="flex items-start gap-2">
                                    <h3 className="line-clamp-2 flex-1 text-sm font-medium text-gray-900">
                                      {article.title}
                                    </h3>
                                    <button
                                      onClick={(e) => {
                                        e.stopPropagation();
                                        toggleLocalFavorite(article.id);
                                      }}
                                      className="flex-shrink-0 rounded p-1 transition-colors hover:bg-gray-100"
                                      title={isFavorite ? '즐겨찾기 해제' : '즐겨찾기 추가'}
                                    >
                                      <Star
                                        className={`h-4 w-4 ${
                                          isFavorite
                                            ? 'fill-yellow-400 text-yellow-400'
                                            : 'text-gray-400 hover:text-yellow-400'
                                        }`}
                                      />
                                    </button>
                                  </div>

                                  <div className="flex items-center justify-between text-xs text-gray-500">
                                    <span className="truncate">
                                      {(article as any).source || '뉴스'}
                                    </span>
                                    <div className="flex items-center gap-2">
                                      <span className="flex items-center gap-1">
                                        <Clock className="h-3 w-3" />
                                        {formatTimeAgo(article.newsDate)}
                                      </span>
                                    </div>
                                  </div>
                                </div>

                                {/* 본문 보기 버튼 */}
                                <div className="flex items-center">
                                  <button
                                    onClick={(e) => {
                                      e.stopPropagation();
                                      handleArticleClick(article);
                                    }}
                                    className="group flex items-center gap-1.5 rounded-full bg-brand-main-500 px-3 py-2 text-xs font-semibold text-white shadow-md transition-all duration-200 hover:scale-105 hover:bg-brand-main-700 hover:shadow-lg focus:outline-none focus:ring-2 focus:ring-brand-main-500 focus:ring-offset-2"
                                    title="뉴스 원문 보기"
                                  >
                                    <ExternalLink className="h-3 w-3 transition-transform group-hover:translate-x-0.5" />
                                    본문 보기
                                  </button>
                                </div>
                              </div>
                            </div>
                          </div>
                        );
                      })}
                  </div>

                  {mainNewsTotalPages > 1 && (
                    <div className="mt-6">
                      <Pagination
                        currentPage={mainNewsCurrentPage}
                        totalPages={mainNewsTotalPages}
                        onPageChange={handleMainNewsPageChange}
                        onPrevious={handleMainNewsPrevious}
                        onNext={handleMainNewsNext}
                        hasNext={mainNewsCurrentPage < mainNewsTotalPages}
                        hasPrev={mainNewsCurrentPage > 1}
                      />
                    </div>
                  )}

                  {(!Array.isArray(mainNews) || mainNews.length === 0) && !mainNewsLoading && (
                    <div className="py-12 text-center text-sm text-gray-500">
                      선택한 날짜에 해당하는 뉴스가 없습니다.
                    </div>
                  )}
                </>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* ▶ 날짜 클릭 모달 (더 크게) */}
      {/* {dayModalOpen && (
        <div
          className="fixed inset-0 z-[10000] flex items-center justify-center bg-black/40 p-2 sm:p-4"
          onClick={() => setDayModalOpen(false)}
        >
          <div
            className="max-h-[85vh] w-full max-w-[95vw] overflow-y-auto rounded-2xl border border-gray-200 bg-white shadow-2xl sm:w-[720px] md:w-[880px] lg:w-[1040px] xl:w-[1200px]"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="sticky top-0 z-10 flex items-center justify-between border-b bg-white/90 p-4 backdrop-blur">
              <div className="text-base font-semibold text-gray-900">{dayModalDate}의 뉴스</div>
              <button
                className="rounded-md p-2 text-gray-500 hover:bg-gray-100"
                onClick={() => setDayModalOpen(false)}
                aria-label="닫기"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <div className="p-4">
              {dayModalLoading ? (
                <div className="flex h-40 items-center justify-center text-sm text-gray-500">
                  불러오는 중…
                </div>
              ) : dayModalArticles.length === 0 ? (
                <div className="py-12 text-center text-sm text-gray-500">
                  해당 날짜의 뉴스가 없습니다.
                </div>
              ) : (
                <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3">
                  {dayModalArticles.map((a) => (
                    <div
                      key={a.id}
                      className="overflow-hidden rounded-lg border border-gray-200 bg-white"
                    >
                      <div className="h-36 w-full overflow-hidden bg-gray-100">
                        {a.imageUrl ? (
                          <img
                            src={a.imageUrl}
                            alt={a.title}
                            className="h-full w-full object-cover"
                            loading="lazy"
                          />
                        ) : (
                          <div className="flex h-full items-center justify-center text-xs text-gray-400">
                            이미지 없음
                          </div>
                        )}
                      </div>
                      <div className="p-3">
                        <h3 className="mb-2 line-clamp-2 text-sm font-semibold text-gray-900">
                          {a.title}
                        </h3>
                        {a.summary && (
                          <p className="mb-3 line-clamp-2 text-xs text-gray-600">{a.summary}</p>
                        )}
                        <div className="flex items-center justify-between text-[11px] text-gray-500">
                          <span className="truncate">{(a as any).source || '뉴스'}</span>
                          <span>{a.newsDate}</span>
                        </div>
                        <button
                          onClick={() => handleArticleClick(a)}
                          className="mt-3 inline-flex w-full items-center justify-center gap-1.5 rounded-lg bg-emerald-500 px-3 py-2 text-xs font-semibold text-white hover:bg-emerald-600"
                        >
                          <ExternalLink className="h-3 w-3" />
                          원문 보기
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      )} */}
    </div>
  );
}
