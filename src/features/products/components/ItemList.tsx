// src/features/products/components/ItemList.tsx
import { useNavigate } from 'react-router-dom';
import { ProductCard } from './ProductCard';
import Pagination from '../../../components/blocks/Pagination';
import { useItemList } from '../hooks/useItemList';
// import { useAuthStore } from '../../../shared/stores/useAuthStore';
import { Button } from '../../../components/atoms/Button';

export function ItemList() {
  const navigate = useNavigate();
  const {
    items,
    adCards,
    count,
    currentPage,
    totalPages,
    startIndex,
    endIndex,
    query,
    category,
    handlePageChange,
    handlePrevious,
    handleNext,
  } = useItemList();

  // const isLoggedIn = useAuthStore((s) => s.isLoggedIn);
  const isLoggedIn = true;

  return (
    <div>
      {/* 검색 결과 정보 */}
      <div className="mb-6 flex items-center justify-between">
        <div className="text-sm text-gray-600">
          장터 상품 <span className="font-semibold text-emerald-600">{count}개</span>
          {query && <span> • &quot;{query}&quot; 검색결과</span>}
          {category && <span> • {category} 카테고리</span>}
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
                title="물건 팔기"
              >
                물건 팔기
              </Button>
            </div>
          )}

          {totalPages > 1 && (
            <div className="text-xs text-gray-400">
              {currentPage} / {totalPages} 페이지
            </div>
          )}
        </div>
      </div>

      {/* 광고 섹션 */}
      {adCards.length > 0 && (
        <section className="mb-6">
          <div className="mb-2 flex items-center gap-2">
            <span className="text-xs font-extrabold text-black/50">스폰서</span>
            <h2 className="text-base font-extrabold text-black">추천 광고</h2>
          </div>
          <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-4">
            {adCards.map((ad) => (
              <ProductCard
                key={`${ad.id}`}
                name={ad.name}
                price={ad.price}
                imageUrl={ad.imageUrl ? [ad.imageUrl] : undefined}
                onClick={() => navigate(`/products/item/${ad.id}`)}
                isAds
              />
            ))}
          </div>
        </section>
      )}

      {/* 상품 리스트 */}
      {items.length > 0 ? (
        <div className="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-4">
          {items.map((product) => (
            <ProductCard
              key={product.id}
              name={product.name}
              text={product.text}
              price={product.price}
              imageUrl={product.imageUrl}
              onClick={() => navigate(`/products/item/${product.id}`)}
            />
          ))}
        </div>
      ) : (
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
