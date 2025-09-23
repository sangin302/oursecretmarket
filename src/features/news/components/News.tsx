import * as React from 'react';
import { DndProvider } from 'react-dnd';
import { HTML5Backend } from 'react-dnd-html5-backend';
import { TouchBackend } from 'react-dnd-touch-backend';
import { DraggableNewsList } from './DraggableNewsList';
import { DroppableNewsCard } from './DroppableNewsCard';
import type {
  NewsArticle,
  NewsFilter,
  FavoritesNewsArticle,
} from '../types/news.models';
import { NewsFilters } from './NewsFilters';
import { NewsGrid } from './NewsGrid';
import ImageWithFallback from './ImageWithFallback';
import { X, ExternalLink } from 'lucide-react';
import { useNewsStore } from '../stores/useNewsStore';
import {
  getRecentNews,
  getNewsList,
  getFavoritesNews,
} from '../services/news.service';
import { NewsCategory } from '../types/enum/news.category.enum';
import Pagination from '../../../components/blocks/Pagination';

function formatKDate(iso: string) {
  try {
    const d = new Date(iso);
    if (Number.isNaN(d.getTime())) return '';
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}.${m}.${day}`;
  } catch {
    return '';
  }
}

function hostFrom(url: string) {
  try {
    const u = new URL(url);
    return u.hostname.replace(/^www\./, '');
  } catch {
    return '뉴스';
  }
}

export default function News() {
  const [filter, setFilter] = React.useState<NewsFilter>({ category: NewsCategory.ALL });
  const { favoriteIds, addFavorite, removeFavorite } = useNewsStore();

  // API 데이터 상태
  const [mainNews, setMainNews] = React.useState<NewsArticle[]>([]);
  const [gridNews, setGridNews] = React.useState<NewsArticle[]>([]);
  const [, setPagination] = React.useState({
    currentPage: 0,
    totalPages: 0,
    totalItems: 0,
    itemsPerPage: 6,
  });
  const [, setIsLoading] = React.useState(true);

  // 주요 뉴스 페이지네이션 상태
  const [mainNewsCurrentPage, setMainNewsCurrentPage] = React.useState(1);
  const [mainNewsTotalPages, setMainNewsTotalPages] = React.useState(1);
  const [mainNewsTotalElements, setMainNewsTotalElements] = React.useState(0);
  const [mainNewsLoading, setMainNewsLoading] = React.useState(false);
  const MAIN_NEWS_PAGE_SIZE = 6;

  // 주요 뉴스 로드
  const loadMainNews = React.useCallback(async (page: number) => {
    try {
      setMainNewsLoading(true);

      try {
        const response = await getNewsList(page, MAIN_NEWS_PAGE_SIZE);
        setMainNews(response.data.content);
        setMainNewsCurrentPage(page);
        setMainNewsTotalPages(response.data.totalPages);
        setMainNewsTotalElements(response.data.totalElements);
      } catch (apiError) {
        console.warn('주요 뉴스 API 호출 실패, 테스트 데이터 사용:', apiError);
        // setMainNews(carouselTestData);
        // setMainNewsCurrentPage(page);
        // setMainNewsTotalPages(1);
        // setMainNewsTotalElements(carouselTestData.length);
      }
    } catch (error) {
      console.error('주요 뉴스 로드 실패:', error);
      setMainNews([]);
      setMainNewsTotalPages(1);
      setMainNewsTotalElements(0);
    } finally {
      setMainNewsLoading(false);
    }
  }, []);

  // 그리드 뉴스 로드 (카테고리 필터)
  const loadGridNews = React.useCallback(async (category: string) => {
    try {
      setIsLoading(true);
      const categoryParam = category === NewsCategory.ALL ? category : (category as NewsCategory);

      console.log(`그리드 뉴스 로드 시작:`, { category, categoryParam });

      try {
        const response = await getRecentNews(categoryParam);
        console.log(`API 응답 성공:`, response);

        setGridNews(response.data);
        setPagination({
          currentPage: 0,
          totalPages: Math.ceil(response.data.length / 6),
          totalItems: response.data.length,
          itemsPerPage: 6,
        });
      } catch (apiError) {
        console.warn('API 호출 실패, 테스트 데이터 사용:', apiError);

        // setGridNews(testData);
        // setPagination({
        //   currentPage: 0,
        //   totalPages: Math.ceil(testData.length / 6),
        //   totalItems: testData.length,
        //   itemsPerPage: 6,
        // });
      }
    } catch (error) {
      console.error('그리드 뉴스 로드 실패:', error);
      setGridNews([]);
      setPagination({
        currentPage: 0,
        totalPages: 0,
        totalItems: 0,
        itemsPerPage: 6,
      });
    } finally {
      setIsLoading(false);
    }
  }, []);

  // 초기 데이터 로드
  React.useEffect(() => {
    void loadMainNews(1);
    void loadGridNews(filter.category);
  }, [loadMainNews, loadGridNews, filter.category]);

  // 전체 기사 맵 (필요 시)
  // const allArticles = React.useMemo(() => [...mainNews, ...gridNews], [mainNews, gridNews]);
  // const allById = React.useMemo(
  //   () => new Map<string, NewsArticle>(allArticles.map((a: any) => [a.id, a])),
  //   [allArticles],
  // );

  // 화면 리스트(필터 반영): 그리드 뉴스 사용
  const filteredArticles = React.useMemo(() => [...gridNews], [gridNews]);

  // 즐겨찾기 기사 로딩 (동기/비동기 대응)
  const [favoriteArticles, setFavoriteArticles] = React.useState<FavoritesNewsArticle[]>([]);
  React.useEffect(() => {
    Promise.resolve(getFavoritesNews(favoriteIds))
      .then((res: any) => {
        const list = Array.isArray(res) ? res : res?.data;
        setFavoriteArticles(list ?? []);
      })
      .catch(() => setFavoriteArticles([]));
  }, [favoriteIds]);

  // 클릭 - 외부 뉴스 사이트로 이동
  const handleArticleClick = (article: NewsArticle) => {
    if (article.newsUrl) {
      try {
        // URL 유효성 검사
        // const url = new URL(article.newsUrl);

        // 안전한 외부 링크 열기 (새 탭)
        window.open(article.newsUrl, '_blank', 'noopener,noreferrer');

        console.log('뉴스 기사로 이동:', article.title, '→', article.newsUrl);
      } catch (error) {
        console.warn('유효하지 않은 URL:', article.newsUrl, error);

        // 유효하지 않은 URL일 경우 기본 동작
        alert('유효하지 않은 뉴스 링크입니다.');
      }
    } else {
      console.warn('뉴스 URL이 없습니다:', article.title);
      alert('뉴스 링크를 찾을 수 없습니다.');
    }
  };

  // 드롭 핸들러: 즐겨찾기 추가
  const handleFavoriteArticleDrop = (article: NewsArticle | null) => {
    if (article) addFavorite(article.id);
  };

  // 즐겨찾기 제거
  const handleRemoveFavorite = (articleId: string) => {
    removeFavorite(Number(articleId));
  };

  // DnD 백엔드
  const isTouchDevice = typeof window !== 'undefined' && 'ontouchstart' in window;
  const backend = isTouchDevice ? TouchBackend : HTML5Backend;
  const backendOptions = isTouchDevice
    ? { enableTouchEvents: true, enableMouseEvents: true, delayTouchStart: 120 }
    : undefined;

  // 주요 뉴스 페이지네이션 핸들러
  const handleMainNewsPageChange = React.useCallback(
    (page: number) => {
      if (page < 1 || page > mainNewsTotalPages || page === mainNewsCurrentPage) return;
      void loadMainNews(page);
    },
    [mainNewsCurrentPage, mainNewsTotalPages, loadMainNews],
  );
  const handleMainNewsPrevious = React.useCallback(() => {
    if (mainNewsCurrentPage <= 1) return;
    void loadMainNews(mainNewsCurrentPage - 1);
  }, [mainNewsCurrentPage, loadMainNews]);
  const handleMainNewsNext = React.useCallback(() => {
    void loadMainNews(mainNewsCurrentPage + 1);
  }, [mainNewsCurrentPage, loadMainNews]);

  return (
    <DndProvider backend={backend as any} options={backendOptions as any}>
      <div className="bg-gray-50 pt-[var(--navbar-h,64px)]">
        <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
          <div className="grid grid-cols-1 gap-6 lg:grid-cols-9">
            {/* 중앙: 필터 + 그리드 */}
            <div className="lg:col-span-6">
              <NewsFilters filter={filter} onFilterChange={setFilter} />
              <NewsGrid articles={filteredArticles} onArticleClick={handleArticleClick} />
            </div>

            {/* 우측: 드롭존 + 즐겨찾기 */}
            <div className="lg:col-span-3">
              <div className="space-y-6 lg:sticky lg:top-20">
                <div className="bg-brand-main-50 mt-4 rounded-lg border border-brand-main-400 p-4">
                  <div className="flex items-center gap-2 text-brand-main-700">
                    <span className="text-lg">💡</span>
                    <div>
                      <p className="text-brand-main-600 text-sm font-medium">드래그 앤 드롭 기능</p>
                      <p className="text-xs">
                        캐러셀과 목록의 기사를 드래그해서 위 카드에 저장하세요!
                      </p>
                    </div>
                  </div>
                </div>

                <div className="space-y-4">
                  {/* 즐겨찾기 드롭존 */}
                  <DroppableNewsCard
                    title={`⭐ 즐겨찾기 (${favoriteArticles.length}/5)`}
                    description={
                      favoriteArticles.length >= 5
                        ? '최대 5개까지만 저장 가능합니다'
                        : '중요한 기사를 드래그해서 저장하세요'
                    }
                    onArticleDrop={handleFavoriteArticleDrop}
                    droppedArticle={null}
                    isMaxReached={favoriteArticles.length >= 5}
                  />

                  {/* 저장된 즐겨찾기 목록 */}
                  {favoriteArticles.length > 0 && (
                    <div className="space-y-2">
                      <h3 className="text-sm font-semibold text-gray-900">저장된 즐겨찾기</h3>
                      <div className="max-h-64 space-y-2 overflow-y-auto">
                        {favoriteArticles.map((article, index) => (
                          <div
                            key={article.id}
                            className="hover:border-brand-main-300 hover:bg-brand-main-50/50 group relative cursor-pointer rounded-lg border border-gray-200 bg-white p-2 shadow-sm transition-all hover:shadow-md"
                            onClick={() => handleArticleClick(article as any)}
                            title="클릭하여 뉴스 기사 보기"
                          >
                            <div className="flex items-start gap-2">
                              <div className="flex h-5 w-5 items-center justify-center rounded-full bg-brand-main-400 text-xs font-medium text-white">
                                {index + 1}
                              </div>

                              {/* 썸네일 */}
                              <div className="h-12 w-16 flex-shrink-0 overflow-hidden rounded-md">
                                <ImageWithFallback
                                  src={article.imageUrl || ''}
                                  alt={article.title}
                                  className="h-full w-full object-cover object-center"
                                  wrapperClassName="block h-full w-full"
                                  placeholderBgClassName="bg-gray-100"
                                  fallback={
                                    <div className="flex h-full w-full items-center justify-center bg-gray-100 text-xs text-gray-400">
                                      📰
                                    </div>
                                  }
                                  showSkeleton={false}
                                />
                              </div>

                              <div className="min-w-0 flex-1">
                                <h4 className="line-clamp-2 text-xs font-medium text-gray-900">
                                  {article.title}
                                </h4>
                                <div className="mt-1 flex items-center justify-between">
                                  <p className="text-xs text-gray-500">
                                    {hostFrom(article.newsUrl)} · {formatKDate(article.newsDate)}
                                  </p>
                                  <button
                                    onClick={(e) => {
                                      e.stopPropagation();
                                      handleArticleClick(article as any);
                                    }}
                                    className="flex items-center gap-1 rounded-full bg-brand-main-500 px-2.5 py-1 text-xs font-medium text-white"
                                    title="뉴스 원문 보기"
                                  >
                                    <ExternalLink className="h-2.5 w-2.5 transition-transform group-hover:translate-x-0.5" />
                                    본문 보기
                                  </button>
                                </div>
                              </div>

                              <button
                                onClick={(e) => {
                                  e.stopPropagation(); // 부모 클릭 이벤트 방지
                                  handleRemoveFavorite(article.id.toString());
                                }}
                                aria-label="즐겨찾기 제거"
                                title="제거"
                                className="pointer-events-none inline-flex h-6 w-6 items-center justify-center rounded-full border border-red-200 bg-white/90 text-red-600 opacity-0 shadow-sm backdrop-blur transition-all duration-200 ease-out hover:bg-red-50 hover:text-red-700 hover:shadow focus:outline-none focus-visible:ring-2 focus-visible:ring-red-400 focus-visible:ring-offset-2 group-hover:pointer-events-auto group-hover:opacity-100"
                              >
                                <X className="h-3.5 w-3.5" strokeWidth={2.5} />
                                <span className="sr-only">즐겨찾기 제거</span>
                              </button>
                            </div>
                          </div>
                        ))}
                      </div>
                    </div>
                  )}
                </div>
              </div>
            </div>
          </div>

          {/* 주요 뉴스 섹션 */}
          <div className="mb-8">
            <div className="mb-4 flex items-center justify-between">
              <h2 className="text-lg font-semibold text-gray-900">주요 뉴스 (드래그 가능)</h2>
              {mainNewsTotalElements > 0 && (
                <div className="text-sm text-gray-600">
                  총 {mainNewsTotalElements}개 • {mainNewsCurrentPage}/{mainNewsTotalPages} 페이지
                </div>
              )}
            </div>

            {mainNewsLoading && mainNews.length === 0 ? (
              <div className="py-12 text-center text-sm text-gray-500">로딩 중…</div>
            ) : (
              <>
                <DraggableNewsList
                  articles={mainNews}
                  title=""
                  favoriteIds={favoriteIds.map((id) => id.toString())}
                />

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
              </>
            )}
          </div>
        </div>
      </div>
    </DndProvider>
  );
}