// src/features/products/components/ManitoList.tsx
import { useCallback, useEffect, useMemo, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { ProductCard } from '../ProductCard';
import Pagination from '../../../../components/blocks/Pagination';
import { Button } from '../../../../components/atoms/Button';
import { ProductType } from '../../types/enum/product.type.enum';
import { ProductCategory } from '../../types/enum/product.category.enum';
import type {
  ProductOrder,
  ProductSortBy,
  Product,
  AdvertisementProduct,
  ProductsListResponse,
} from '../../types/products.model';
import {
  listProductsByType,
  searchProducts,
  ProductsNormalizer,
  getAdvertisementProducts,
} from '../../services/products.service';
import AdProductGrid from '../item/AdProductGrid';

const PAGE_SIZE = 20;

export function ManitoList() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  const isLoggedIn = true;

  // 쿼리 파라미터
  const query = searchParams.get('q') ?? '';
  const category = (searchParams.get('category') ?? '') as ProductCategory | '';
  const boolSoldParam = searchParams.get('boolSold');
  const sortByParam = (searchParams.get('sortBy') ?? 'CREATED_AT') as ProductSortBy;
  const orderParam = (searchParams.get('order') ?? 'DESC') as ProductOrder;

  const boolSold =
    boolSoldParam === null
      ? undefined
      : boolSoldParam === 'true'
        ? true
        : boolSoldParam === 'false'
          ? false
          : undefined;

  // 데이터 상태
  const [items, setItems] = useState<Product[]>([]);
  const [adProducts, setAdProducts] = useState<AdvertisementProduct[]>([]);
  const [adLoading, setAdLoading] = useState(false);

  // 페이지네이션
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState<string | null>(null);

  const startIndex = useMemo(() => (currentPage - 1) * PAGE_SIZE + 1, [currentPage]);
  const endIndex = useMemo(
    () => Math.min(startIndex + items.length - 1, totalElements),
    [startIndex, items.length, totalElements],
  );
  const count = items.length;

  // 광고 상품 로드 함수
  const loadAdProducts = async () => {
    try {
      setAdLoading(true);
      const res = await getAdvertisementProducts(ProductType.MANITO);
      setAdProducts(res.data.advertisements || []);
    } catch (e: any) {
      console.error('광고 상품 로드 실패:', e);
      setAdProducts([]);
    } finally {
      setAdLoading(false);
    }
  };

  // loadPage 함수
  const loadPage = async (page: number) => {
    try {
      setLoading(true);
      setErr(null);

      // 검색어가 있으면 검색 API 사용, 없으면 목록 API 사용
      const res: ProductsListResponse = query.trim()
        ? await searchProducts({
            keyword: query,
            type: ProductType.MANITO, // 마니또는 카테고리 없이 type만 필수
            page: page,
            size: PAGE_SIZE,
            sortBy: sortByParam,
            order: orderParam,
          })
        : await listProductsByType(ProductType.MANITO, {
            page: page,
            size: PAGE_SIZE,
            category: category || undefined,
            boolSold,
            sortBy: sortByParam,
            order: orderParam,
          });

      const normalized = res.data.products.map(ProductsNormalizer.fromList);
      setItems(normalized);

      setCurrentPage(page);
      setTotalPages(res.data.pagination.totalPages);
      setTotalElements(res.data.pagination.totalElements);
      setLoading(false);
    } catch (e: any) {
      console.error(e);
      setErr(e?.message ?? '목록을 불러오지 못했습니다.');
      setLoading(false);
    }
  };

  useEffect(() => {
    setCurrentPage(1);
    void loadPage(1);
  }, [query, category, boolSold, sortByParam, orderParam]);

  // 광고 상품 로드 (모든 페이지에서)
  useEffect(() => {
    void loadAdProducts();
  }, []);

  const handlePageChange = useCallback(
    (page: number) => {
      if (page < 1 || page > totalPages || page === currentPage) return;
      void loadPage(page);
    },
    [currentPage, totalPages],
  );

  const handlePrevious = useCallback(() => {
    if (currentPage <= 1) return;
    void loadPage(currentPage - 1);
  }, [currentPage]);

  const handleNext = useCallback(() => {
    void loadPage(currentPage + 1);
  }, [currentPage]);

  return (
    <div>
      {/* 검색 결과 정보 */}
      <div className="mb-6 flex items-center justify-between">
        <div className="text-sm text-gray-600">
          마니또 <span className="font-semibold text-emerald-600">{count}개</span>
          {query && <span> • &quot;{query}&quot; 검색결과</span>}
        </div>

        {/* 오른쪽 영역: 버튼 + 페이지 표시를 '같은' 컨테이너로 묶기 */}
        <div className="flex items-center gap-3">
          {isLoggedIn && (
            <div className="relative inline-flex">
              <Button
                type="button"
                onClick={() => navigate('/products/manito/create')}
                variant="primary"
                rounded="full"
                size="md"
                title="마니또 글쓰기"
              >
                마니또 글쓰기
              </Button>
            </div>
          )}

          {currentPage > 1 && (
            <div className="text-xs text-gray-400">
              {currentPage} / {totalPages} 페이지
            </div>
          )}
        </div>
      </div>

      {/* 에러/로딩 */}
      {err && (
        <div className="mb-4 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
          {err}
        </div>
      )}
      {loading && items.length === 0 && (
        <div className="py-12 text-center text-sm text-gray-500">로딩 중…</div>
      )}

      {/* 광고 섹션 - 모든 페이지에서 표시 */}
      {(() => {
        const shouldShowAds = adProducts.length > 0 || adLoading;
        return shouldShowAds ? (
          <AdProductGrid products={adProducts} loading={adLoading} type="MANITO" />
        ) : null;
      })()}

      {/* 마니또 리스트 */}
      {!loading && items.length > 0 ? (
        <div className="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-4">
          {items.map((product) => (
            <ProductCard
              key={product.productId}
              name={product.name}
              text={product.text}
              price={product.price}
              images={product.images}
              onClick={() => navigate(`/products/manito/${product.productId}`)}
              boolSold={product.boolSold}
              type="MANITO"
            />
          ))}
        </div>
      ) : !loading && items.length === 0 ? (
        <div className="py-16 text-center">
          <div className="mb-4 text-6xl">🤔</div>
          <div className="mb-2 text-lg font-medium text-gray-600">
            {query ? `"${query}"에 대한 마니또가 없어요` : '마니또가 없어요'}
          </div>
          <div className="text-sm text-gray-400">
            {query ? '다른 검색어로 시도해보세요' : '곧 새로운 마니또가 나타날 거예요'}
          </div>
        </div>
      ) : null}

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

      {totalElements > 0 && (
        <div className="mt-4 text-center text-xs text-gray-400">
          {startIndex}-{endIndex}개 표시 중 (총 {totalElements}개)
        </div>
      )}
    </div>
  );
}
