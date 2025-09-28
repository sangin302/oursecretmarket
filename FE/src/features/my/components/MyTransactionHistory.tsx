import { useEffect, useState } from 'react';
import {
  fetchTrades,
  fetchMyPosts,
  fetchTaxHistory,
  fetchFavoriteNews,
} from '../service/api/myApi';
import Pagination from '../../../components/blocks/Pagination';
import type {
  TradeItem,
  Product,
  PostListRequestParams,
  ApiResponse,
  ProductListResponse,
  Tax,
  TaxHistoryResponse,
  FavoriteNews,
  FavoriteNewsRequestParams,
} from '../types/Trade';

const CATEGORY_TABS = [
  { key: 'post', label: '내가 쓴 글' },
  { key: 'trade', label: '거래내역 조회' },
  { key: 'tax', label: '세금내역 조회' },
  { key: 'favorite-news', label: '뉴스 즐겨찾기 조회' },
];

const SUB_TABS = [
  { key: 'ITEM', label: '장터' },
  { key: 'MANITO', label: '마니또' },
];

// 서버 예시 응답의 currentSize=5에 맞춤
const PAGE_SIZE = 5;

// 세금내역 요청 전용 파라미터 타입(날짜 범위 제거)
type TaxHistoryRequestParams = {
  page: number;
  size: number;
};

export function MyTransactionHistory() {
  const [category, setCategory] = useState<'post' | 'trade' | 'tax' | 'favorite-news'>('post');
  const [subTab, setSubTab] = useState<'ITEM' | 'MANITO'>('ITEM');
  const [page, setPage] = useState(1);

  const [trades, setTrades] = useState<TradeItem[]>([]);
  const [totalTradePages, setTotalTradePages] = useState(1);

  const [posts, setPosts] = useState<Product[]>([]);
  const [totalPostPages, setTotalPostPages] = useState(1);

  const [taxes, setTaxes] = useState<Tax[]>([]);
  const [totalTaxPages, setTotalTaxPages] = useState(1);
  const [taxHasNext, setTaxHasNext] = useState(false); // 서버 hasNext 반영

  const [favoriteNews, setFavoriteNews] = useState<FavoriteNews[]>([]);
  const [totalFavoriteNewsPages, setTotalFavoriteNewsPages] = useState(1);

  // 카테고리 전환 시 페이지 초기화
  const onCategoryChange = (key: 'post' | 'trade' | 'tax' | 'favorite-news') => {
    setCategory(key);
    setPage(1);
  };
  const onSubTabChange = (key: 'ITEM' | 'MANITO') => {
    setSubTab(key);
    setPage(1);
  };

  // 페이지 이동
  const handlePageChange = (newPage: number) => setPage(newPage);
  const handlePrevious = () => page > 1 && setPage((p) => p - 1);
  const handleNext = () => page < totalPages && setPage((p) => p + 1);

  // 거래내역
  useEffect(() => {
    async function loadTrades() {
      try {
        const res = await fetchTrades(
          { page, pageSize: PAGE_SIZE },
          subTab === 'ITEM' ? 'ITEM' : subTab,
        );
        setTrades(res.data?.trades ?? []);
        setTotalTradePages(res.data?.pagination?.totalPages ?? 1);
      } catch (error) {
        console.error('Failed to load trades:', error);
      }
    }
    if (category === 'trade') loadTrades();
  }, [category, page, subTab]);

  // 내가 쓴 글
  useEffect(() => {
    async function loadPosts() {
      try {
        const params: PostListRequestParams = { page, size: PAGE_SIZE, type: subTab };
        const res: ApiResponse<ProductListResponse> = await fetchMyPosts(params);
        setPosts(res.data?.products ?? []);
        setTotalPostPages(res.data?.pagination?.totalPages ?? 1);
      } catch (error) {
        console.error('Failed to load posts:', error);
      }
    }
    if (category === 'post') loadPosts();
  }, [category, page, subTab]);

  // 세금내역 (서버 pagination 사용)
  useEffect(() => {
    async function loadTaxes() {
      try {
        const params: TaxHistoryRequestParams = { page, size: PAGE_SIZE };
        const res: TaxHistoryResponse = await fetchTaxHistory(params as any);

        const list = res?.data?.taxes ?? [];
        const pg = res?.data?.pagination;

        const currentSize = pg?.pageSize ?? PAGE_SIZE;
        const totalElements = pg?.totalElements ?? list.length ?? 0;
        const computedTotalPages = Math.max(1, Math.ceil(totalElements / currentSize));
        const serverHasNext = Boolean(pg?.hasNext);

        setTaxes(list);
        setTotalTaxPages(computedTotalPages);
        setTaxHasNext(serverHasNext);
      } catch (error) {
        console.error('Failed to load taxes:', error);
        setTaxes([]);
        setTotalTaxPages(1);
        setTaxHasNext(false);
      }
    }
    if (category === 'tax') loadTaxes();
  }, [category, page]);

  // 즐겨찾기 뉴스
  useEffect(() => {
    async function loadFavoriteNews() {
      try {
        const favoriteIds = JSON.parse(localStorage.getItem('news-favorites') || '[]') as number[];
        if (favoriteIds.length === 0) {
          setFavoriteNews([]);
          setTotalFavoriteNewsPages(1);
          return;
        }
        const params: FavoriteNewsRequestParams = { ids: favoriteIds, page, size: PAGE_SIZE };
        const res = await fetchFavoriteNews(params);
        setFavoriteNews(res.data?.content ?? []);
        setTotalFavoriteNewsPages(res.data?.pageInfo?.totalPages ?? 1);
      } catch (error) {
        console.error('Failed to load favorite news:', error);
        setFavoriteNews([]);
        setTotalFavoriteNewsPages(1);
      }
    }
    if (category === 'favorite-news') loadFavoriteNews();
  }, [category, page]);

  // 표시 데이터 선택
  const getDisplayData = () => {
    if (category === 'post') return posts;
    if (category === 'trade') return trades;
    if (category === 'tax') return taxes;
    if (category === 'favorite-news') return favoriteNews;
    return [];
  };
  const displayData = getDisplayData();

  // 총 페이지 계산 (카테고리별로 다른 소스)
  const totalPages =
    category === 'post'
      ? totalPostPages
      : category === 'tax'
        ? totalTaxPages
        : category === 'trade'
          ? totalTradePages
          : category === 'favorite-news'
            ? totalFavoriteNewsPages
            : 1;

  return (
    <section className="mx-auto mt-10 flex w-full max-w-7xl flex-col items-center">
      <div className="to-brand-point-50 w-full rounded-2xl border-2 border-brand-main-500 bg-gradient-to-br from-white px-6 pb-8 pt-6 shadow-lg">
        {/* 카테고리 탭 */}
        <div className="mb-6 flex gap-3">
          {CATEGORY_TABS.map((tab) => (
            <button
              key={tab.key}
              onClick={() =>
                onCategoryChange(tab.key as 'post' | 'trade' | 'tax' | 'favorite-news')
              }
              className={`w-48 rounded-xl border-2 px-4 py-3 text-base font-semibold transition-all duration-200 ${
                category === tab.key
                  ? 'from-brand-main-100 to-brand-point-100 border-brand-main-400 bg-gradient-to-r text-brand-main-500 shadow-md'
                  : 'hover:to-brand-point-25 hover:border-brand-main-200 border-gray-200 bg-white text-gray-700 hover:bg-gradient-to-r hover:from-gray-50'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>

        {/* 서브 탭 (세금/즐겨찾기에는 없음) */}
        {category !== 'tax' && category !== 'favorite-news' && (
          <div className="mb-6 flex gap-3">
            {SUB_TABS.map((sub) => (
              <button
                key={sub.key}
                onClick={() => onSubTabChange(sub.key as 'ITEM' | 'MANITO')}
                className={`rounded-xl border-2 px-6 py-2 text-[15px] font-medium transition-all duration-200 ${
                  subTab === sub.key
                    ? 'from-brand-main-100 to-brand-point-100 border-brand-main-400 bg-gradient-to-r text-brand-main-500 shadow-md'
                    : 'hover:to-brand-point-25 border-gray-200 bg-white text-gray-700 hover:border-brand-main-400 hover:bg-gradient-to-r hover:from-gray-50'
                }`}
              >
                {sub.label}
              </button>
            ))}
          </div>
        )}

        {/* 컨텐츠 박스 */}
        <div className="mb-6 min-h-[280px] w-full">
          {category === 'post' ? (
            displayData.length > 0 ? (
              <div className="space-y-3">
                {(displayData as Product[]).map((post) => (
                  <div
                    key={post.productId}
                    className="relative flex cursor-pointer items-center justify-between rounded-xl border-2 border-blue-200 bg-gradient-to-r from-blue-50 to-indigo-50 px-6 py-4 shadow-md transition-all duration-200 hover:from-blue-100 hover:to-indigo-100 hover:shadow-lg"
                    onClick={() => {
                      window.location.href = `/products/${post.type}/${post.productId}`;
                    }}
                  >
                    <div className="flex items-center gap-4">
                      {post.thumbnailImage && (
                        <img
                          src={post.thumbnailImage}
                          alt={post.name}
                          className="h-14 w-14 rounded-xl border-2 border-blue-200 object-cover"
                          onError={(e) => {
                            e.currentTarget.style.display = 'none';
                          }}
                        />
                      )}
                      <div>
                        <div className="text-base font-semibold text-gray-800">{post.name}</div>
                        <div className="mt-1 flex items-center text-sm text-blue-600">
                          <span className="rounded-full bg-blue-100 px-2 py-1 text-xs font-medium text-blue-700">
                            {new Date(post.createdAt).toLocaleDateString()}
                          </span>
                        </div>
                      </div>
                    </div>
                    <div className="bg-gradient-to-r from-blue-600 to-indigo-600 bg-clip-text text-lg font-bold text-transparent">
                      {post.price.toLocaleString()} 쌀
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="flex h-full flex-col items-center justify-center py-20 text-gray-500">
                <div className="mb-4 text-6xl">📝</div>
                <div className="text-xl font-semibold">작성한 글이 없습니다</div>
                <div className="mt-2 text-sm">첫 번째 상품을 등록해보세요!</div>
              </div>
            )
          ) : category === 'trade' ? (
            displayData.length > 0 ? (
              <div className="space-y-3">
                {(displayData as TradeItem[]).map((trade) => (
                  <div
                    key={trade.tradeId}
                    className="relative flex items-center justify-between rounded-xl border-2 border-emerald-200 bg-gradient-to-r from-emerald-50 to-teal-50 px-6 py-4 shadow-md transition-all duration-200 hover:from-emerald-100 hover:to-teal-100 hover:shadow-lg"
                  >
                    <div className="flex items-center gap-4">
                      <div>
                        <div className="text-base font-semibold text-gray-800">{trade.title}</div>
                        <div className="mt-1 text-sm text-emerald-600">
                          <span className="rounded-full bg-emerald-100 px-2 py-1 text-xs font-medium text-emerald-700">
                            {new Date(trade.createdAt).toLocaleDateString()}
                          </span>
                        </div>
                      </div>
                    </div>
                    <div className="bg-gradient-to-r from-emerald-600 to-teal-600 bg-clip-text text-lg font-bold text-transparent">
                      {trade.ssal.toLocaleString()} 쌀
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="flex h-full flex-col items-center justify-center py-20 text-gray-500">
                <div className="text-xl font-semibold">거래내역이 없습니다</div>
                <div className="mt-2 text-sm">첫 번째 거래를 시작해보세요!</div>
              </div>
            )
          ) : category === 'tax' ? (
            displayData.length > 0 ? (
              <div className="space-y-3">
                {(displayData as Tax[]).map((tax) => (
                  <div
                    key={`${tax.amount}-${tax.createdAt}`}
                    className="relative rounded-xl border-2 border-red-200 bg-gradient-to-r from-red-50 to-pink-50 px-6 py-4 shadow-md transition-all duration-200 hover:from-red-100 hover:to-pink-100 hover:shadow-lg"
                  >
                    <div className="flex items-center justify-between">
                      <div className="flex items-center gap-4">
                        <div>
                          <div className="text-base font-semibold text-gray-800">세금 납부</div>
                          <div className="mt-1 text-sm text-red-600">
                            <span className="rounded-full bg-red-100 px-2 py-1 text-xs font-medium text-red-700">
                              {new Date(tax.createdAt).toLocaleDateString('ko-KR', {
                                year: 'numeric',
                                month: 'numeric',
                                day: 'numeric',
                              })}
                            </span>
                          </div>
                        </div>
                      </div>
                      <div className="bg-gradient-to-r from-red-600 to-pink-600 bg-clip-text text-lg font-bold text-transparent">
                        {tax.amount.toLocaleString()} 쌀
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="flex h-full flex-col items-center justify-center py-20 text-gray-500">
                <div className="mb-4 text-6xl">💸</div>
                <div className="text-xl font-semibold">세금내역이 없습니다</div>
                <div className="mt-2 text-sm">아직 세금을 낸 기록이 없어요!</div>
              </div>
            )
          ) : category === 'favorite-news' ? (
            displayData.length > 0 ? (
              <div className="space-y-3">
                {(displayData as FavoriteNews[]).map((news) => (
                  <div
                    key={news.id}
                    className="relative flex cursor-pointer items-center justify-between rounded-xl border-2 border-amber-200 bg-gradient-to-r from-amber-50 to-yellow-50 px-6 py-4 shadow-md transition-all duration-200 hover:from-amber-100 hover:to-yellow-100 hover:shadow-lg"
                    onClick={() => {
                      window.open(news.newsUrl, '_blank');
                    }}
                  >
                    <div className="flex items-center gap-4">
                      {news.imageUrl && (
                        <img
                          src={news.imageUrl}
                          alt={news.title}
                          className="h-14 w-14 rounded-xl border-2 border-amber-200 object-cover"
                          onError={(e) => {
                            e.currentTarget.style.display = 'none';
                          }}
                        />
                      )}
                      <div className="flex-1">
                        <div className="line-clamp-2 text-base font-semibold text-gray-800">
                          {news.title}
                        </div>
                        <div className="mt-1 text-sm text-amber-600">
                          <span className="rounded-full bg-amber-100 px-2 py-1 text-xs font-medium text-amber-700">
                            {new Date(news.newsDate).toLocaleDateString('ko-KR')}
                          </span>
                        </div>
                      </div>
                    </div>
                    <div className="flex items-center gap-2 text-amber-600">
                      <span className="text-sm font-medium">뉴스 보기</span>
                      <svg
                        className="h-5 w-5"
                        fill="none"
                        viewBox="0 0 24 24"
                        stroke="currentColor"
                      >
                        <path
                          strokeLinecap="round"
                          strokeLinejoin="round"
                          strokeWidth={2}
                          d="M9 5l7 7-7 7"
                        />
                      </svg>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="flex h-full flex-col items-center justify-center py-20 text-gray-500">
                <div className="mb-4 text-6xl">📰</div>
                <div className="text-xl font-semibold">즐겨찾기한 뉴스가 없습니다</div>
                <div className="mt-2 text-sm">관심있는 뉴스를 즐겨찾기해보세요!</div>
              </div>
            )
          ) : null}
        </div>

        {/* 페이지네이션 */}
        <div className="mt-4 flex justify-center">
          <Pagination
            currentPage={page}
            totalPages={totalPages}
            onPageChange={handlePageChange}
            onPrevious={handlePrevious}
            onNext={handleNext}
            hasNext={category === 'tax' ? taxHasNext : page < totalPages}
            hasPrev={page > 1}
            className="border-brand-main-200 rounded-xl border-2 bg-white px-4 py-2 shadow-md"
          />
        </div>
      </div>
    </section>
  );
}
