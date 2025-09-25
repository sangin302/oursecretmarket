import React, { useEffect, useState } from 'react';
import { fetchTrades } from '../service/api/myApi';
import { fetchMyPosts } from '../service/api/myApi'; // 새 API import
import type {
  TradeItem,
  Product,
  PostListRequestParams,
  ApiResponse,
  ProductListResponse,
} from '../types/Trade';

type Tax = {
  id: number;
  desc: string;
  type: string;
  date: string;
};

const CATEGORY_TABS = [
  { key: 'post', label: '내가 쓴 글' },
  { key: 'trade', label: '거래내역 조회' },
  { key: 'tax', label: '세금내역 조회' },
];

const SUB_TABS = [
  { key: 'ITEM', label: '장터' },
  { key: 'MANITO', label: '마니또' },
  { key: 'ALL', label: 'ALL' }, // 만약 ALL도 필요하면 타입에 추가 가능
];

const PAGE_SIZE = 20;

export function MyTransactionHistory() {
  const [category, setCategory] = useState<'post' | 'trade' | 'tax'>('post');
  const [subTab, setSubTab] = useState<'ITEM' | 'MANITO'>('ITEM');
  const [page, setPage] = useState(1);
  const [trades, setTrades] = useState<TradeItem[]>([]);
  const [posts, setPosts] = useState<Product[]>([]);
  const [totalPostPages, setTotalPostPages] = useState(1);

  const sampleTaxes: Tax[] = [
    { id: 1, desc: '2025년 1학기 세금내역', type: 'all', date: '2025-04-01' },
  ];

  // 예시: 사용자 ID는 상수로 지정.
  const myUserId = 1;

  useEffect(() => {
    async function loadTrades() {
      try {
        const res = await fetchTrades({
          page,
          pageSize: PAGE_SIZE,
          fromDate: '2025-01-01',
          toDate: '2030-12-31',
        });
        setTrades(res.data.trades);
      } catch (error) {
        console.error('거래내역 로드 실패', error);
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
          userId: myUserId,
          page,
          pageSize: PAGE_SIZE,
        };
        console.log('내 글 목록 API 호출 중...', { subTab, params });
        const res: ApiResponse<ProductListResponse> = await fetchMyPosts(subTab, params);
        console.log('내 글 목록 응답:', res);
        setPosts(res.data.products);
        setTotalPostPages(res.data.pagination.totalPages);
        console.log('상태에 저장된 내 글 목록:', res.data.products);
      } catch (err: any) {
        console.error('내 글 목록 로드 실패', err);
        if (err.response) {
          console.error('서버 응답 헤더:', err.response.headers);
        } else if (err.request) {
          console.error('응답 없음, 요청 정보:', err.request);
        } else {
          console.error('오류 메시지:', err.message);
        }
        console.error('에러 객체:', err);
      }
    }
    if (category === 'post') {
      loadPosts();
    }
  }, [category, page, subTab]);

  const getFilteredData = () => {
    if (category === 'post') {
      // ALL 처리 필요시 아래처럼 수정 필요
      return subTab === 'ITEM' ? posts : posts.filter((p) => p.type.toUpperCase() === subTab);
    }
    if (category === 'trade') {
      return subTab === 'MANITO'
        ? trades
        : trades.filter((t) => t.tradeType.toUpperCase() === subTab);
    }
    if (category === 'tax') {
      return sampleTaxes;
    }
    return [];
  };

  const filteredData = getFilteredData();
  const totalPages =
    category === 'post' ? totalPostPages : Math.ceil(filteredData.length / PAGE_SIZE);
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

        {/* 컨텐츠 박스 */}
        <div className="mb-4 min-h-[240px] w-full rounded-xl">
          {category === 'post' ? (
            paginatedData.length > 0 ? (
              (paginatedData as Product[]).map((post) => (
                <div
                  key={post.productId}
                  className="relative mb-2 flex items-center justify-between rounded-md border-2 border-green-400 bg-white px-5 py-2 shadow-md hover:bg-gray-100"
                >
                  <div className="absolute right-3 top-3 flex h-6 w-6 items-center justify-center rounded-full bg-red-500 text-white shadow-lg">
                    <svg
                      xmlns="http://www.w3.org/2000/svg"
                      className="h-4 w-4"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      strokeWidth={2}
                    >
                      <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        d="M15 17h5l-1.405-1.405M19 13V8a7 7 0 10-14 0v5l-1.405 1.405A1 1 0 004 18h16a1 1 0 001-1v-3z"
                      />
                    </svg>
                  </div>
                  <div>
                    <div className="text-sm font-semibold">{post.name}</div>
                    <div className="mt-1 flex items-center text-xs text-gray-400">
                      <span>📅</span>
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
              (paginatedData as TradeItem[])
                .filter((trade) => subTab === 'ITEM' || trade.tradeType.toUpperCase() === subTab)
                .map((trade) => (
                  <div
                    key={trade.tradeId}
                    className="relative mb-2 flex items-center justify-between rounded-md border-2 border-green-400 bg-white px-5 py-2 shadow-md hover:bg-gray-100"
                  >
                    <div className="absolute right-3 top-3 flex h-6 w-6 items-center justify-center rounded-full bg-red-500 text-white shadow-lg">
                      <svg
                        xmlns="http://www.w3.org/2000/svg"
                        className="h-4 w-4"
                        fill="none"
                        viewBox="0 0 24 24"
                        stroke="currentColor"
                        strokeWidth={2}
                      >
                        <path
                          strokeLinecap="round"
                          strokeLinejoin="round"
                          d="M15 17h5l-1.405-1.405M19 13V8a7 7 0 10-14 0v5l-1.405 1.405A1 1 0 004 18h16a1 1 0 001-1v-3z"
                        />
                      </svg>
                    </div>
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
            paginatedData.length > 0 ? (
              (paginatedData as Tax[]).map((tax) => (
                <div
                  key={tax.id}
                  className="relative mb-2 flex items-center justify-between rounded-md border-2 border-green-400 bg-white px-5 py-2 shadow-md hover:bg-gray-100"
                >
                  <div
                    className="absolute flex h-6 w-6 items-center justify-center rounded-full bg-red-500 text-white shadow-lg"
                    style={{ top: '3px', right: '3px' }}
                  >
                    <svg
                      xmlns="http://www.w3.org/2000/svg"
                      className="h-4 w-4"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      strokeWidth={2}
                    >
                      <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        d="M15 17h5l-1.405-1.405M19 13V8a7 7 0 10-14 0v5l-1.405 1.405A1 1 0 004 18h16a1 1 0 001-1v-3z"
                      />
                    </svg>
                  </div>

                  <div>
                    <div className="text-sm font-semibold">{tax.desc}</div>
                    <div className="text-xs text-gray-600">{tax.date}</div>
                  </div>
                </div>
              ))
            ) : (
              <div className="pt-8 text-gray-400">세금내역이 없습니다.</div>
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
