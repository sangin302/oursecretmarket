import { useSearchParams } from 'react-router-dom';
import { useMemo } from 'react';
import { ProductCard } from '../../features/products/components/ProductCard';
import type { Product } from '../../features/products/types/products.model';
import Pagination from '../../components/blocks/Pageination';

// 더미 JSON (상품/광고)
import productsMock from '../../features/products/services/item.json';
import itemAdsMock from '../../features/products/services/item-ads.json';

// --- 상품 Raw 타입 ---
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

// 광고 API 타입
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
// 광고 정규화 + 필터/정렬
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

// 안전 number 파서
const toInt = (v: string | null, fallback: number) => {
  const n = Number(v);
  return Number.isFinite(n) && n >= 1 ? n : fallback;
};

export default function ItemListPage() {
  const [params, setParams] = useSearchParams();
  const q = params.get('q')?.trim() ?? '';
  const category = params.get('category')?.trim() ?? '';
  const currentPage = toInt(params.get('page'), 1);
  const itemsPerPage = 16;

  // 상품 필터/정규화
  const { allItems, count } = useMemo(() => {
    const mock = productsMock as unknown as MockResponse;

    const filtered = (mock.data.products ?? [])
      .filter((p: RawProduct) => p.type === 'ITEM')
      .filter((p: RawProduct) => {
        const byQuery =
          !q || p.name.includes(q) || p.text.includes(q) || (p.category ?? '').includes(q);
        const byCat = !category || p.category === category;
        return byQuery && byCat;
      })
      .map(normalize);

    return { allItems: filtered, count: filtered.length };
  }, [q, category]);

  // 광고 계산 (상단 고정, 페이지네이션 제외)
  const adCards = useMemo(() => {
    const resp = itemAdsMock as unknown as AdResponse;
    return normalizeAds(resp);
  }, []);

  // 페이지네이션
  const totalPages = Math.ceil(count / itemsPerPage);
  const startIndex = (currentPage - 1) * itemsPerPage;
  const endIndex = startIndex + itemsPerPage;
  const currentItems = allItems.slice(startIndex, endIndex);

  const handlePageChange = (page: number) => {
    setParams((prev) => {
      const sp = new URLSearchParams(prev);
      sp.set('page', String(page));
      if (q) sp.set('q', q);
      else sp.delete('q');
      if (category) sp.set('category', category);
      else sp.delete('category');
      return sp;
    });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handlePrevious = () => currentPage > 1 && handlePageChange(currentPage - 1);
  const handleNext = () => currentPage < totalPages && handlePageChange(currentPage + 1);

  return (
    <div>
      {/* 검색 결과 정보 */}
      <div className="mb-6 flex items-center justify-between">
        <div className="text-sm text-gray-600">
          장터 상품 <span className="font-semibold text-emerald-600">{count}개</span>
          {q && <span> • &quot;{q}&quot; 검색결과</span>}
          {category && <span> • {category} 카테고리</span>}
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

      {/* 상품 리스트 */}
      {currentItems.length > 0 ? (
        <div className="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-4">
          {currentItems.map((product: Product) => (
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
          <div className="mb-4 text-6xl">🔍</div>
          <div className="mb-2 text-lg font-medium text-gray-600">
            {q || category ? '조건에 맞는 상품이 없습니다' : '상품이 없습니다'}
          </div>
          <div className="text-sm text-gray-400">
            {q || category ? '다른 조건으로 검색해보세요' : '곧 새로운 상품이 등록될 예정입니다'}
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

      {/* 모바일 보조 정보 */}
      {totalPages > 1 && (
        <div className="mt-4 text-center text-xs text-gray-400">
          {startIndex + 1}-{Math.min(endIndex, count)}개 표시 중 (총 {count}개)
        </div>
      )}
    </div>
  );
}
