import { useEffect, useState } from 'react';
import { fetchTrades, fetchMyPosts, fetchTaxHistory } from '../service/api/myApi';
import type {
  TradeItem,
  Product,
  PostListRequestParams,
  ApiResponse,
  ProductListResponse,
  Tax,
  TaxHistoryResponse,
} from '../types/Trade';

const CATEGORY_TABS = [
  { key: 'post', label: '내가 쓴 글' },
  { key: 'trade', label: '거래내역 조회' },
  { key: 'tax', label: '세금내역 조회' },
];

const SUB_TABS = [
  { key: 'ITEM', label: '장터' },
  { key: 'MANITO', label: '마니또' },
];

const PAGE_SIZE = 5;

interface Props {
  userId: number;
}

export function MyTransactionHistory({ userId }: Props) {
  const [category, setCategory] = useState<'post' | 'trade' | 'tax'>('post');
  const [subTab, setSubTab] = useState<'ITEM' | 'MANITO'>('ITEM');
  const [page, setPage] = useState(1);

  const [trades, setTrades] = useState<TradeItem[]>([]);
  const [totalTradePages, setTotalTradePages] = useState(1);

  const [posts, setPosts] = useState<Product[]>([]);
  const [totalPostPages, setTotalPostPages] = useState(1);

  const [taxes, setTaxes] = useState<Tax[]>([]);
  const [totalTaxPages, setTotalTaxPages] = useState(1);

  useEffect(() => {
    async function loadTrades() {
      try {
        const res = await fetchTrades({
          page,
          pageSize: PAGE_SIZE,
          fromDate: '2025-01-01',
          toDate: '2030-12-31',
        });
        setTrades(res.data?.trades ?? []);
        setTotalTradePages(res.data?.pagination?.totalPages ?? 1);
      } catch (error) {
        console.error('Failed to load trades:', error);
      }
    }
    if (category === 'trade') {
      loadTrades();
    }
  }, [category, page]);

  useEffect(() => {
    async function loadPosts() {
      try {
        const params: PostListRequestParams = {
          userId,
          page,
          size: PAGE_SIZE,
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
  }, [category, page, subTab, userId]);

  useEffect(() => {
    async function loadTaxes() {
      try {
        const params: PostListRequestParams = {
          page,
          size: PAGE_SIZE,
          fromDate: '2025-01-01',
          toDate: '2030-12-31',
          userId: 123,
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
  }, [category, page, userId]);

  const getFilteredData = () => {
    if (category === 'post') {
      return subTab === 'ITEM' ? posts : posts.filter((p) => p.type.toUpperCase() === subTab);
    }
    if (category === 'trade') {
      return trades.filter((t) =>
        subTab === 'ITEM' ? true : t.tradeType.toUpperCase() === subTab,
      );
    }
    if (category === 'tax') {
      return taxes;
    }
    return [];
  };

  const filteredData = getFilteredData();

  const totalPages =
    category === 'post'
      ? totalPostPages
      : category === 'tax'
        ? totalTaxPages
        : category === 'trade'
          ? totalTradePages
          : 1;

  const paginatedData = filteredData.slice((page - 1) * PAGE_SIZE, page * PAGE_SIZE);

  const onCategoryChange = (key: 'post' | 'trade' | 'tax') => {
    setCategory(key);
    setPage(1);
  };

  const onSubTabChange = (key: 'ITEM' | 'MANITO') => {
    setSubTab(key);
    setPage(1);
  };

  return (
    <section className="mx-auto mt-12 flex w-full max-w-7xl flex-col items-center">
      <div className="w-full rounded-xl border-2 border-green-400 bg-white px-4 pb-8 pt-4 shadow-md">
        {/* 카테고리 탭 */}
        <div className="mb-4 flex gap-3">
          {CATEGORY_TABS.map((tab) => (
            <button
              key={tab.key}
              onClick={() => onCategoryChange(tab.key as 'post' | 'trade' | 'tax')}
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
        {category !== 'tax' && (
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
            paginatedData.length > 0 ? (
              (paginatedData as Product[]).map((post) => (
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
                  <div className="px-2 text-base font-bold">{post.price.toLocaleString()}쌀</div>
                </div>
              ))
            ) : (
              <div className="flex h-full flex-col items-center justify-center py-20 text-3xl font-semibold text-black">
                🐰 거래내역이 없습니다.
              </div>
            )
          ) : category === 'trade' ? (
            paginatedData.length > 0 ? (
              (paginatedData as TradeItem[]).map((trade) => (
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
                  <div className="px-2 text-base font-bold">{trade.ssal.toLocaleString()}P</div>
                </div>
              ))
            ) : (
              <div className="flex h-full flex-col items-center justify-center py-20 text-3xl font-semibold text-black">
                🐰 거래내역이 없습니다.
              </div>
            )
          ) : category === 'tax' ? (
            taxes.length > 0 ? (
              taxes.map((tax) => (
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
          ) : null}
        </div>

        {/* 페이지네이션 */}
        <div className="mt-2 flex justify-center gap-2">
          {Array.from({ length: totalPages }, (_, i) => (
            <button
              key={i}
              onClick={() => setPage(i + 1)}
              className={`h-7 w-7 rounded-md text-base font-bold ${
                page === i + 1
                  ? 'bg-green-400 text-white shadow-md'
                  : 'border border-gray-200 bg-white text-gray-600 hover:bg-gray-100'
              }`}
              style={{ boxShadow: page === i + 1 ? '0 2px 6px rgba(60,180,99,0.12)' : undefined }}
            >
              {i + 1}
            </button>
          ))}
        </div>
      </div>
    </section>
  );
}
