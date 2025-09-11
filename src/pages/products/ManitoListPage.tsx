// src/pages/products/ManitoListPage.tsx
import { useSearchParams } from 'react-router-dom';
import { useMemo } from 'react';
import type { Product } from '../../features/products/types/products.model';
import Pagination from '../../components/blocks/Pageination';
import ProductCard from '../../features/products/components/ProductCard';

// 더미 JSON (경로는 pages → services 상대경로)
import manitoMock from '../../features/products/services/manito.json';
import manitoAdsMock from '../../features/products/services/manito-ads.json';

// --- 더미 JSON 타입 (ItemListPage와 동일한 구조) ---
type RawProduct = {
  id: number;
  name: string;
  text: string;
  imageUrl: string[] | null;
  type: 'ITEM' | 'MANITO';
  category: string;
  price: number;
  isSold: boolean;
  createdAt: string;
  updatedAt: string;
  deletedAt: string | null;
  userId: number;
  boolActive: boolean;
};

type MockResponse = {
  code: string;
  message: string;
  status: number;
  data: {
    products: RawProduct[];
    cursor: { current?: string; next?: string; hasNext: boolean };
  };
  timestamp: string;
};

type AdRaw = {
  id: number;
  name: string;
  price: number;
  imageUrls?: string[];
  type: string;
  category: string;
  seller?: { id: number; nickname?: string; grade?: number; className?: string };
  createdAt: string;
};

type AdResponse = {
  code: string;
  message: string;
  status: number;
  data: { products: AdRaw[] };
  timestamp: string;
};

// --- Raw → Product 정규화 ---
function normalize(r: RawProduct): Product {
  return {
    id: String(r.id),
    name: r.name,
    text: r.text,
    price: r.price,
    imageUrl: Array.isArray(r.imageUrl) ? r.imageUrl : undefined,
    category: r.category as Product['category'],
    type: r.type as Product['type'],
    createdAt: r.createdAt,
    updatedAt: r.updatedAt,
    userId: String(r.userId),
  };
}
const pickImage = (urls?: string[]) =>
  urls?.find((u) => !u.includes('google.com/url')) ?? urls?.[0];

type AdCardVM = { id: number; name: string; price: number; imageUrl?: string };
function normalizeAds(resp: AdResponse, limit = 4): AdCardVM[] {
  const list = resp?.data?.products ?? [];
  return [...list]
    .sort((a, b) => Date.parse(b.createdAt) - Date.parse(a.createdAt))
    .slice(0, limit)
    .map((p) => ({
      id: p.id,
      name: p.name,
      price: p.price,
      imageUrl: pickImage(p.imageUrls),
    }));
}

// 안전한 number 파서
const toInt = (v: string | null, fallback: number) => {
  const n = Number(v);
  return Number.isFinite(n) && n >= 1 ? n : fallback;
};

export default function ManitoListPage() {
  const [params, setParams] = useSearchParams();
  const q = (params.get('q') ?? '').trim();
  const currentPage = toInt(params.get('page'), 1);
  const itemsPerPage = 16; // 4열 그리드에 맞춤

  // 더미 데이터 읽기 + 필터 + 정규화 (메모이제이션)
  const { allItems, count } = useMemo(() => {
    const mock = manitoMock as unknown as MockResponse;

    const filtered = (mock.data.products ?? [])
      .filter((p) => p.type === 'MANITO')
      .filter((p) => {
        const byQuery =
          !q || p.name.includes(q) || p.text.includes(q) || (p.category ?? '').includes(q);
        return byQuery;
      })
      .map(normalize); // Product 타입으로 변환

    return { allItems: filtered, count: filtered.length };
  }, [q]);

  // 광고 계산 (상단 고정, 페이지네이션 제외)
  const adCards = useMemo(() => {
    const resp = manitoAdsMock as unknown as AdResponse;
    return normalizeAds(resp);
  }, []);

  // 페이지네이션
  const totalPages = Math.ceil(count / itemsPerPage);
  const startIndex = (currentPage - 1) * itemsPerPage;
  const endIndex = startIndex + itemsPerPage;
  const currentItems = allItems.slice(startIndex, endIndex);

  // 페이지 변경 핸들러
  const handlePageChange = (page: number) => {
    setParams((sp) => {
      sp.set('page', String(page));
      if (q) sp.set('q', q);
      else sp.delete('q');
      return sp;
    });

    // 페이지 변경 시 스크롤을 맨 위로
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handlePrevious = () => currentPage > 1 && handlePageChange(currentPage - 1);
  const handleNext = () => currentPage < totalPages && handlePageChange(currentPage + 1);

  return (
    <div>
      {/* 검색 결과 정보 */}
      <div className="mb-6 flex items-center justify-between">
        <div className="text-sm text-gray-600">
          마니또 <span className="font-semibold text-emerald-600">{count}개</span>
          {q && <span> • &quot;{q}&quot; 검색결과</span>}
        </div>
        {totalPages > 1 && (
          <div className="text-xs text-gray-400">
            {currentPage} / {totalPages} 페이지
          </div>
        )}
      </div>

      {/* 광고 섹션 (최상단, ProductCard + isAds) */}
      {adCards.length > 0 && (
        <section className="mb-6">
          <div className="mb-2 flex items-center gap-2">
            <span className="text-xs font-extrabold text-black/50">스폰서</span>
            <h2 className="text-base font-extrabold text-black">추천 광고</h2>
          </div>
          <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-4">
            {adCards.map((ad) => (
              <ProductCard
                key={`ad-${ad.id}`}
                name={ad.name}
                price={ad.price}
                imageUrl={ad.imageUrl ? [ad.imageUrl] : undefined}
                isAds
              />
            ))}
          </div>
        </section>
      )}

      {/* 마니또 리스트 */}
      {currentItems.length > 0 ? (
        <div className="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-4">
          {currentItems.map((product) => (
            <ProductCard
              key={product.id}
              name={product.name}
              text={product.text}
              price={product.price}
              imageUrl={product.imageUrl}
            />
          ))}
        </div>
      ) : (
        <div className="py-16 text-center">
          <div className="mb-4 text-6xl">🤔</div>
          <div className="mb-2 text-lg font-medium text-gray-600">
            {q ? `"${q}"에 대한 마니또가 없어요` : '마니또가 없어요'}
          </div>
          <div className="text-sm text-gray-400">
            {q ? '다른 검색어로 시도해보세요' : '곧 새로운 마니또가 나타날 거예요'}
          </div>
        </div>
      )}

      {/* 페이지네이션 */}
      {totalPages > 1 && (
        <div className="mt-12">
          <Pagination
            currentPage={currentPage}
            totalPages={totalPages}
            onPageChange={handlePageChange}
            onPrevious={handlePrevious}
            onNext={handleNext}
            hasNext={currentPage < totalPages}
            hasPrev={currentPage > 1}
          />
        </div>
      )}

      {/* 페이지 정보 (모바일에서 보조 정보) */}
      {totalPages > 1 && (
        <div className="mt-4 text-center text-xs text-gray-400">
          {startIndex + 1}-{Math.min(endIndex, count)}개 표시 중 (총 {count}개)
        </div>
      )}
    </div>
  );
}
