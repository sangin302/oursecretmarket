import { useSearchParams } from 'react-router-dom';
import { useMemo } from 'react';
import { ProductCard } from '../../features/products/components/ProductCard';
import type { Product } from '../../features/products/types/products.model';
import Pagination from '../../components/blocks/Pageination';

// 더미 JSON (경로는 pages → services 상대경로)
import productsMock from '../../features/products/services/item.json';

// --- 더미 JSON 타입 (샘플에 맞춤) ---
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

// 안전한 number 파서
const toInt = (v: string | null, fallback: number) => {
  const n = Number(v);
  return Number.isFinite(n) && n >= 1 ? n : fallback;
};

export default function ItemListPage() {
  const [params, setParams] = useSearchParams();
  const q = params.get('q')?.trim() ?? '';
  const category = params.get('category')?.trim() ?? '';
  const currentPage = toInt(params.get('page'), 1);
  const itemsPerPage = 9; // 3열 그리드에 맞춤

  // 더미 데이터 읽기 + 필터 + 정규화 (메모이제이션)
  const { allItems, count } = useMemo(() => {
    const mock = productsMock as MockResponse;

    const filtered = (mock.data.products ?? [])
      .filter((p) => p.type === 'ITEM')
      .filter((p) => {
        const byQuery =
          !q || p.name.includes(q) || p.text.includes(q) || (p.category ?? '').includes(q);
        const byCat = !category || p.category === category;
        return byQuery && byCat;
      })
      .map(normalize); // Product 타입으로 변환

    return { allItems: filtered, count: filtered.length };
  }, [q, category]);

  // 페이지네이션 계산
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
      if (category) sp.set('category', category);
      else sp.delete('category');
      return sp;
    });

    // 페이지 변경 시 스크롤을 맨 위로
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handlePrevious = () => {
    if (currentPage > 1) {
      handlePageChange(currentPage - 1);
    }
  };

  const handleNext = () => {
    if (currentPage < totalPages) {
      handlePageChange(currentPage + 1);
    }
  };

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

      {/* 상품 리스트 */}
      {currentItems.length > 0 ? (
        <div className="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-3">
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

      {/* 페이지 정보 (모바일에서 보조 정보) */}
      {totalPages > 1 && (
        <div className="mt-4 text-center text-xs text-gray-400">
          {startIndex + 1}-{Math.min(endIndex, count)}개 표시 중 (총 {count}개)
        </div>
      )}
    </div>
  );
}
