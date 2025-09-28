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

const PAGE_SIZE = 5;

export function MyTransactionHistory() {
  const [category, setCategory] = useState<'post' | 'trade' | 'tax' | 'favorite-news'>('post');
  const [subTab, setSubTab] = useState<'ITEM' | 'MANITO'>('ITEM');
  const [page, setPage] = useState(1);

  const [trades, setTrades] = useState<TradeItem[]>([]);
  const [totalTradePages, setTotalTradePages] = useState(1);

  const [posts, setPosts] = useState<Product[]>([]);
  const [totalPostPages, setTotalPostPages] = useState(1);

  const [taxes, setTaxes] = useState<Tax[]>([]);
  const [, setTotalTaxPages] = useState(1);

  const [favoriteNews, setFavoriteNews] = useState<FavoriteNews[]>([]);
  const [totalFavoriteNewsPages, setTotalFavoriteNewsPages] = useState(1);

  useEffect(() => {
    async function loadTrades() {
      try {
        const res = await fetchTrades(
          {
            page,
            pageSize: PAGE_SIZE,
          },
          subTab === 'ITEM' ? 'ITEM' : subTab,
        );
        setTrades(res.data?.trades ?? []);
        setTotalTradePages(res.data?.pagination?.totalPages ?? 1);
      } catch (error) {
        console.error('Failed to load trades:', error);
      }
    }
    if (category === 'trade') {
      loadTrades();
    }
  }, [category, page, subTab]);

  useEffect(() => {
    async function loadPosts() {
      try {
        const params: PostListRequestParams = {
          page,
          size: PAGE_SIZE,
          type: subTab === 'ITEM' ? 'ITEM' : subTab,
        };
        const res: ApiResponse<ProductListResponse> = await fetchMyPosts(params);
        setPosts(res.data?.products ?? []);
        setTotalPostPages(res.data?.pagination?.totalPages ?? 1);
      } catch (error) {
        console.error('Failed to load posts:', error);
      }
    }
    if (category === 'post') {
      loadPosts();
    }
  }, [category, page, subTab]);

  useEffect(() => {
    async function loadTaxes() {
      try {
        const params: PostListRequestParams = {
          page,
          size: PAGE_SIZE,
        };
        const res: TaxHistoryResponse = await fetchTaxHistory(params);
        setTaxes(res.data?.taxes ?? []);
        setTotalTaxPages(res.data?.pagination?.totalPages ?? 1);
      } catch (error) {
        console.error('Failed to load taxes:', error);
      }
    }
    if (category === 'tax') {
      loadTaxes();
    }
  }, [category, page]);

  useEffect(() => {
    async function loadFavoriteNews() {
      try {
        // localStorage에서 즐겨찾기 ids 가져오기
        const favoriteIds = JSON.parse(localStorage.getItem('news-favorites') || '[]') as number[];

        if (favoriteIds.length === 0) {
          setFavoriteNews([]);
          setTotalFavoriteNewsPages(1);
          return;
        }

        const params: FavoriteNewsRequestParams = {
          ids: favoriteIds,
          page,
          size: PAGE_SIZE,
        };

        const res = await fetchFavoriteNews(params);
        setFavoriteNews(res.data?.content ?? []);
        setTotalFavoriteNewsPages(res.data?.pageInfo?.totalPages ?? 1);
      } catch (error) {
        console.error('Failed to load favorite news:', error);
        setFavoriteNews([]);
        setTotalFavoriteNewsPages(1);
      }
    }
    if (category === 'favorite-news') {
      loadFavoriteNews();
    }
  }, [category, page]);

  const getDisplayData = () => {
    if (category === 'post') {
      // API에서 이미 type으로 필터되고 페이지네이션된 데이터 사용
      return posts;
    }
    if (category === 'trade') {
      // API에서 이미 type으로 필터되고 페이지네이션된 데이터 사용
      return trades;
    }
    if (category === 'tax') {
      // 세금 데이터만 클라이언트에서 페이지네이션
      const start = (page - 1) * PAGE_SIZE;
      const end = start + PAGE_SIZE;
      return taxes.slice(start, end);
    }
    if (category === 'favorite-news') {
      return favoriteNews;
    }
    return [];
  };

  const displayData = getDisplayData();

  const totalPages =
    category === 'post'
      ? totalPostPages
      : category === 'tax'
        ? Math.ceil(taxes.length / PAGE_SIZE)
        : category === 'trade'
          ? totalTradePages
          : category === 'favorite-news'
            ? totalFavoriteNewsPages
            : 1;

  const onCategoryChange = (key: 'post' | 'trade' | 'tax' | 'favorite-news') => {
    setCategory(key);
    setPage(1);
  };

  const onSubTabChange = (key: 'ITEM' | 'MANITO') => {
    setSubTab(key);
    setPage(1);
  };

  const handlePageChange = (newPage: number) => {
    setPage(newPage);
  };

  const handlePrevious = () => {
    if (page > 1) {
      setPage(page - 1);
    }
  };

  const handleNext = () => {
    if (page < totalPages) {
      setPage(page + 1);
    }
  };

  return (
    <section
      className="mx-auto mt-12 flex w-full max-w-7xl flex-col items-center"
      style={{ paddingTop: 'var(--navbar-h, 64px)' }}
    >
      <div className="w-full rounded-xl border-2 border-green-400 bg-white px-4 pb-8 pt-4 shadow-md">
        {/* 카테고리 탭 */}
        <div className="mb-4 flex gap-3">
          {CATEGORY_TABS.map((tab) => (
            <button
              key={tab.key}
              onClick={() =>
                onCategoryChange(tab.key as 'post' | 'trade' | 'tax' | 'favorite-news')
              }
              className={`w-48 rounded-lg border py-2 text-base font-semibold drop-shadow-sm transition ${
                category === tab.key
                  ? 'border-green-400 bg-green-100 text-green-700'
                  : 'border-gray-200 text-gray-700 hover:bg-gray-50'
              }`}
              style={{
                boxShadow: category === tab.key ? '0 2px 6px rgba(60,180,99,0.08)' : undefined,
              }}
            >
              {tab.label}
            </button>
          ))}
        </div>

        {/* 서브 탭 */}
        {category !== 'tax' && category !== 'favorite-news' && (
          <div className="mb-3 flex gap-3">
            {SUB_TABS.map((sub) => (
              <button
                key={sub.key}
                onClick={() => onSubTabChange(sub.key as 'ITEM' | 'MANITO')}
                className={`rounded-lg border px-6 py-2 text-[15px] font-medium ${
                  subTab === sub.key
                    ? 'border-green-400 bg-green-100 text-green-700 shadow'
                    : 'border-gray-200 bg-white text-gray-700 hover:bg-gray-50'
                }`}
                style={{
                  boxShadow: subTab === sub.key ? '0 2px 8px rgba(60,180,99,0.12)' : undefined,
                }}
              >
                {sub.label}
              </button>
            ))}
          </div>
        )}

        {/* 컨텐츠 박스 */}
        <div className="mb-4 min-h-[240px] w-full rounded-xl">
          {category === 'post' ? (
            displayData.length > 0 ? (
              (displayData as Product[]).map((post) => (
                <div
                  key={post.productId}
                  className="relative mb-2 flex cursor-pointer items-center justify-between rounded-md border-2 border-green-400 bg-white px-5 py-2 shadow-md hover:bg-gray-100"
                  onClick={() => {
                    window.location.href = `/products/${post.type}/${post.productId}`;
                  }}
                >
                  <div>
                    <div className="text-sm font-semibold">{post.name}</div>
                    <div className="mt-1 flex items-center text-xs text-gray-400">
                      <span className="ml-1">{new Date(post.createdAt).toLocaleDateString()}</span>
                    </div>
                  </div>
                  <div className="px-2 text-base font-bold">{post.price.toLocaleString()} 쌀</div>
                </div>
              ))
            ) : (
              <div className="flex h-full flex-col items-center justify-center py-20 text-3xl font-semibold text-black">
                🐰 거래내역이 없습니다.
              </div>
            )
          ) : category === 'trade' ? (
            displayData.length > 0 ? (
              (displayData as TradeItem[]).map((trade) => (
                <div
                  key={trade.tradeId}
                  className="relative mb-2 flex items-center justify-between rounded-md border-2 border-green-400 bg-white px-5 py-2 shadow-md hover:bg-gray-100"
                >
                  <div>
                    <div className="text-sm font-semibold">{trade.title}</div>
                    <div className="text-xs text-gray-600">
                      {new Date(trade.createdAt).toLocaleDateString()}
                    </div>
                  </div>
                  <div className="px-2 text-base font-bold">{trade.ssal.toLocaleString()} 쌀</div>
                </div>
              ))
            ) : (
              <div className="flex h-full flex-col items-center justify-center py-20 text-3xl font-semibold text-black">
                🐰 거래내역이 없습니다.
              </div>
            )
          ) : category === 'tax' ? (
            displayData.length > 0 ? (
              (displayData as Tax[]).map((tax) => (
                <div
                  key={`${tax.amount}-${tax.createdAt}`}
                  className="relative mb-2 rounded-md border-2 border-green-400 bg-white px-5 py-2 shadow-md hover:bg-gray-100"
                >
                  <div className="flex items-center">
                    <div className="text-xs text-gray-600">
                      {new Date(tax.createdAt).toLocaleDateString('ko-KR', {
                        year: 'numeric',
                        month: 'numeric',
                        day: 'numeric',
                      })}
                    </div>
                    <div className="flex-1" />
                    <div className="text-base font-bold">{tax.amount.toLocaleString()} 쌀</div>
                  </div>
                </div>
              ))
            ) : (
              <div className="pt-8 text-gray-400">🐰 세금내역이 없습니다.</div>
            )
          ) : category === 'favorite-news' ? (
            displayData.length > 0 ? (
              (displayData as FavoriteNews[]).map((news) => (
                <div
                  key={news.id}
                  className="relative mb-2 flex cursor-pointer items-center justify-between rounded-md border-2 border-green-400 bg-white px-5 py-3 shadow-md hover:bg-gray-100"
                  onClick={() => {
                    window.open(news.newsUrl, '_blank');
                  }}
                >
                  <div className="flex items-center gap-3">
                    {news.imageUrl && (
                      <img
                        src={news.imageUrl}
                        alt={news.title}
                        className="h-12 w-12 rounded-lg object-cover"
                        onError={(e) => {
                          e.currentTarget.style.display = 'none';
                        }}
                      />
                    )}
                    <div>
                      <div className="line-clamp-2 text-sm font-semibold">{news.title}</div>
                      <div className="mt-1 text-xs text-gray-400">
                        {new Date(news.newsDate).toLocaleDateString('ko-KR')}
                      </div>
                    </div>
                  </div>
                  <div className="flex items-center gap-2">
                    <span className="text-xs text-gray-500">뉴스 보기</span>
                    <svg
                      className="h-4 w-4 text-gray-400"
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
              ))
            ) : (
              <div className="flex h-full flex-col items-center justify-center py-20 text-3xl font-semibold text-black">
                📰 즐겨찾기한 뉴스가 없습니다.
              </div>
            )
          ) : null}
        </div>

        {/* 페이지네이션 */}
        <Pagination
          currentPage={page}
          totalPages={totalPages}
          onPageChange={handlePageChange}
          onPrevious={handlePrevious}
          onNext={handleNext}
          hasNext={page < totalPages}
          hasPrev={page > 1}
          className="mt-2"
        />
      </div>
    </section>
  );
}
