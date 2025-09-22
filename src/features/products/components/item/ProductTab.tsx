// src/features/products/components/item-detail/ProductTab.tsx
import type { Product } from '../../types/products.model';
import DepositList from './DepositList';
import InfoStat from './InfoStat';
import { ProductCard } from '../ProductCard';
import Pagination from '../../../../components/blocks/Pagination';
import type { Deposit } from '../../hooks/useDepositsPagination';
import { formatDate, formatPrice, formatCategory } from '../../utils/formatters';
import type { ProductCategory } from '../../types/enum/product.category.enum';

export default function ProductTab({
  product,
  deposits,
  depositStats,
  similarProducts,
  onSellTo,
  currentPage,
  totalPages,
  hasPrev,
  hasNext,
  loading,
  goPrev,
  goNext,
  goTo,
  isOwner,
  onEdit,
  onDelete,
}: {
  product: Product;
  deposits: Deposit[];
  depositStats: { min: number; max: number; avg: number; count: number };
  similarProducts: Product[];
  onSellTo: (depositId: string) => void;
  currentPage: number;
  totalPages: number;
  hasPrev: boolean;
  hasNext: boolean;
  loading: boolean;
  goPrev: () => void;
  goNext: () => void;
  goTo: (pageIndex1Based: number) => void;
  isOwner?: boolean;
  onEdit?: () => void;
  onDelete?: () => void;
}) {
  const handlePageChange = (page: number) => {
    if (!loading) goTo(page);
  };

  return (
    <div className="flex flex-1 flex-col gap-6">
      <div className="rounded-2xl border bg-white p-4 shadow">
        <div className="mb-3 flex items-start justify-between">
          <div className="flex-1">
            <h1 className="mb-1 text-2xl font-extrabold text-neutral-900">{product.name}</h1>
            <p className="text-neutral-500">{product.text || '상세 설명이 없습니다.'}</p>
          </div>
          {isOwner && (
            <div className="ml-4 flex gap-2">
              <button
                onClick={onEdit}
                className="rounded-lg bg-blue-500 px-3 py-1.5 text-sm font-medium text-white transition-colors hover:bg-blue-600"
              >
                수정
              </button>
              <button
                onClick={onDelete}
                className="rounded-lg bg-red-500 px-3 py-1.5 text-sm font-medium text-white transition-colors hover:bg-red-600"
              >
                삭제
              </button>
            </div>
          )}
        </div>
      </div>

      <div className="grid grid-cols-2 gap-3">
        <InfoStat label="카테고리" value={formatCategory(product.category as ProductCategory)} />
        <InfoStat label="가격" value={`${formatPrice(product.price)} ssal`} strong />
        <InfoStat label="등록일" value={formatDate(product.createdAt)} />
        <InfoStat label="수정일" value={formatDate(product.updatedAt)} />
      </div>

      <div className="rounded-2xl border bg-white p-4 shadow">
        <div className="mb-3 flex items-center justify-between">
          <h2 className="text-lg font-extrabold text-emerald-700">구매 희망가</h2>
          <div className="text-xs text-neutral-500">
            {depositStats.count > 0 ? (
              <>
                평균 <b className="text-emerald-700">{formatPrice(depositStats.avg)}</b> ssal · 범위{' '}
                {formatPrice(depositStats.min)}–{formatPrice(depositStats.max)} ssal
              </>
            ) : (
              '아직 제안이 없어요'
            )}
          </div>
        </div>

        <DepositList items={deposits} loading={loading} onSellTo={onSellTo} />

        <Pagination
          currentPage={currentPage}
          totalPages={totalPages}
          onPageChange={handlePageChange}
          onPrevious={goPrev}
          onNext={goNext}
          hasNext={hasNext && !loading}
          hasPrev={hasPrev && !loading}
          className="mt-4"
        />

        {loading && <div className="mt-2 text-center text-xs text-neutral-500">불러오는 중…</div>}
      </div>

      <div className="rounded-2xl border bg-white p-4 shadow">
        <div className="mb-3 flex items-center justify-between">
          <h2 className="text-lg font-extrabold text-emerald-700">같은 카테고리 추천</h2>
          {similarProducts.length > 0 && (
            <div className="text-xs text-neutral-500">
              이 카테고리 평균가&nbsp;
              <b className="text-emerald-700">
                {formatPrice(
                  Math.round(
                    similarProducts.reduce((a, b) => a + (b.price ?? 0), 0) /
                      similarProducts.length,
                  ),
                )}
              </b>{' '}
              ssal
            </div>
          )}
        </div>

        {similarProducts.length > 0 ? (
          <div className="grid grid-cols-2 gap-4 md:grid-cols-2 lg:grid-cols-4">
            {similarProducts.map((p) => (
              <ProductCard
                key={`sim-${p.id}`}
                name={p.name}
                text={p.text}
                price={p.price}
                imageUrl={p.imageUrl}
              />
            ))}
          </div>
        ) : (
          <div className="rounded-xl border border-dashed p-6 text-center text-sm text-neutral-500">
            유사 상품이 아직 없어요. 곧 추천을 보여드릴게요!
          </div>
        )}
      </div>
    </div>
  );
}
