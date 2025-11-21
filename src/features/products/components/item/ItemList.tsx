// src/features/products/components/ItemList.tsx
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
  RawProduct,
  AdvertisementProduct,
} from '../../types/products.model';
import {
  listProductsByType,
  searchProducts,
  ProductsNormalizer,
  getAdvertisementProducts,
} from '../../services/products.service';
import type { ToastState } from '../../../../components/blocks/ToastMessage';
import { ToastDock } from '../../../../components/blocks/ToastDock';
import AdProductGrid from './AdProductGrid';

const PAGE_SIZE = 20;

const CATEGORY_LABELS: Record<ProductCategory | '', string> = {
  [ProductCategory.ALL]: '전체',
  [ProductCategory.STATIONERY]: '학용품',
  [ProductCategory.CLOTHING]: '의류',
  [ProductCategory.HOBBIES]: '취미',
  [ProductCategory.BEAUTY]: '미용',
  [ProductCategory.BOOKS]: '도서',
  [ProductCategory.OTHERS]: '기타',
};

export function ItemList() {
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();

  const isLoggedIn = true;

  // 쿼리 파라미터
  const query = searchParams.get('q') ?? '';
  const category = (searchParams.get('category') ?? '') as ProductCategory | '';
  const boolSoldParam = searchParams.get('boolSold');
  const sortByParam = (searchParams.get('sortBy') ?? 'CREATED_AT') as ProductSortBy;
  const orderParam = (searchParams.get('order') ?? 'DESC') as ProductOrder;

  // Toast 상태
  const [toast, setToast] = useState<ToastState | null>(null);
  const showToast = (payload: Omit<ToastState, 'open'> & { open?: boolean }) =>
    setToast({ open: true, autoCloseMs: 4000, ...payload });
  const closeToast = () => setToast((t) => (t ? { ...t, open: false } : t));

  const boolSold =
    boolSoldParam === null
      ? undefined
      : boolSoldParam === 'true'
        ? true
        : boolSoldParam === 'false'
          ? false
          : undefined;

  // 데이터 상태
  const [items, setItems] = useState<RawProduct[]>([]);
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
  const categoryLabel = useMemo(
    () => (category ? (CATEGORY_LABELS[category] ?? category) : ''),
    [category],
  );
  const count = items.length;

  // 광고 상품 로드 함수
  const loadAdProducts = async () => {
    try {
      setAdLoading(true);
      const res = await getAdvertisementProducts(ProductType.ITEM);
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
      const res = query.trim()
        ? await searchProducts({
            keyword: query,
            category: category || undefined,
            type: ProductType.ITEM,
            page: page,
            size: PAGE_SIZE,
            sortBy: sortByParam,
            order: orderParam,
          })
        : await listProductsByType(ProductType.ITEM, {
            page: page,
            size: PAGE_SIZE,
            category: category || undefined,
            boolSold,
            sortBy: sortByParam,
            order: orderParam,
          });

      const normalized: RawProduct[] = res.data.products.map((raw) =>
        ProductsNormalizer.fromList(raw),
      );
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

  // URL 파라미터에서 성공 메시지 확인
  useEffect(() => {
    const successAction = searchParams.get('success');
    const successMessage = searchParams.get('message');

    if (successAction && successMessage) {
      const variant: ToastState['variant'] = 'success';
      let title = '성공';

      if (successAction === 'deleted') {
        title = '상품 삭제';
      } else if (successAction === 'updated') {
        title = '상품 수정';
      }

      showToast({
        variant,
        title,
        message: decodeURIComponent(successMessage),
      });

      // URL에서 success 파라미터 제거
      const newSearchParams = new URLSearchParams(searchParams);
      newSearchParams.delete('success');
      newSearchParams.delete('message');
      setSearchParams(newSearchParams, { replace: true });
    }
  }, [searchParams, setSearchParams]);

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
    <>
      {toast && (
        <ToastDock
          open={toast.open}
          variant={toast.variant}
          title={toast.title}
          message={toast.message}
          autoCloseMs={toast.autoCloseMs}
          onClose={closeToast}
        />
      )}

      <div>
        {/* 검색 결과 정보 */}
        <div className="mb-6 flex items-center justify-between">
          <div className="text-sm text-gray-600">
            장터 상품 <span className="font-semibold text-emerald-600">{count}개</span>
            {query && <span> • &quot;{query}&quot; 검색결과</span>}
            {category && <span> • {categoryLabel} 카테고리</span>}
          </div>

          <div className="flex items-center gap-3">
            {isLoggedIn && (
              <div className="relative inline-flex">
                <Button
                  type="button"
                  onClick={() => navigate('/products/item/create')}
                  variant="primary"
                  rounded="full"
                  size="md"
                >
                  상품 팔기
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
            <AdProductGrid products={adProducts} loading={adLoading} type="ITEM" />
          ) : null;
        })()}

        {/* 상품 리스트 */}
        {!loading && items.length > 0 ? (
          <div className="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-4">
            {items.map((product) => (
              <ProductCard
                key={product.productId}
                name={product.name}
                price={product.price}
                images={product.thumbnailImage ? [product.thumbnailImage] : undefined}
                onClick={() => navigate(`/products/item/${product.productId}`)}
                boolSold={product.boolSold}
                type="ITEM"
              />
            ))}
          </div>
        ) : !loading && items.length === 0 ? (
          <div className="py-16 text-center">
            <div className="mb-4 text-6xl">🔍</div>
            <div className="mb-2 text-lg font-medium text-gray-600">
              {query || category ? '조건에 맞는 상품이 없습니다' : '상품이 없습니다'}
            </div>
            <div className="text-sm text-gray-400">
              {query || category
                ? '다른 조건으로 검색해보세요'
                : '곧 새로운 상품이 등록될 예정입니다'}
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
    </>
  );
}
