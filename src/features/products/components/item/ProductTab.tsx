// src/features/products/components/item-detail/ProductTab.tsx
import type { ProductDetailResponse } from '../../types/products.model';
import DepositList from './DepositList';
import InfoStat from './InfoStat';
import { ProductCard } from '../ProductCard';
import Pagination from '../../../../components/blocks/Pagination';
import type { Deposit } from '../../types/products.model';
import { formatDate, formatPrice, formatCategory } from '../../utils/formatters';
import type { ProductCategory } from '../../types/enum/product.category.enum';
import { ProductType } from '../../types/enum/product.type.enum';
import { Button } from '../../../../components/atoms/Button';
import { useState, useMemo, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import InputText from '../../../../components/atoms/InputText';
import ManitoDateDisplay from '../common/ManitoDateDisplay';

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
  onSubmitDeposit,
  onCancelDeposit,
  currentUserId,
}: {
  product: ProductDetailResponse['data'];
  deposits: Deposit[];
  depositStats: { min: number; max: number; avg: number; count: number };
  similarProducts: ProductDetailResponse['data'][];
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
  onSubmitDeposit?: (price: string) => void;
  onCancelDeposit?: (depositId: string) => void;
  currentUserId?: string;
}) {
  const navigate = useNavigate();
  const [depositPrice, setDepositPrice] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const isValidPrice = useMemo(() => {
    const n = Number(depositPrice);
    return Number.isFinite(n) && n > 0;
  }, [depositPrice]);

  const handlePageChange = (page: number) => {
    if (!loading) goTo(page);
  };

  const handleSubmitDeposit = useCallback(async () => {
    if (!onSubmitDeposit || !isValidPrice) return;
    setSubmitting(true);
    try {
      await onSubmitDeposit(depositPrice.trim());
      setDepositPrice('');
    } finally {
      setSubmitting(false);
    }
  }, [onSubmitDeposit, isValidPrice, depositPrice]);

  const handleProductClick = useCallback(
    (productId: number) => {
      navigate(`/products/item/${productId}`);
    },
    [navigate],
  );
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
              <Button onClick={onEdit} variant="primary">
                수정
              </Button>
              <Button onClick={onDelete} variant="error">
                삭제
              </Button>
            </div>
          )}
        </div>
      </div>

      {/* 마니또 전용 날짜 표시 */}
      {product.type === ProductType.MANITO ? (
        <ManitoDateDisplay fromDate={product.fromDate} toDate={product.toDate} className="mb-6" />
      ) : (
        <div className="grid grid-cols-2 gap-3">
          <InfoStat label="카테고리" value={formatCategory(product.category as ProductCategory)} />
          <InfoStat label="가격" value={`${formatPrice(product.price)} ssal`} strong />
          <InfoStat label="등록일" value={formatDate(product?.createdAt || '')} />
          <InfoStat
            label="수정일"
            value={formatDate(product?.updatedAt || product?.createdAt || '')}
          />
        </div>
      )}

      {/* 마니또는 가격 정보를 별도로 표시 */}
      {product.type === ProductType.MANITO && (
        <div className="grid grid-cols-2 gap-3">
          <InfoStat label="가격" value={`${formatPrice(product.price)} ssal`} strong />
          <InfoStat label="등록일" value={formatDate(product?.createdAt || '')} />
          <InfoStat
            label="수정일"
            value={formatDate(product?.updatedAt || product?.createdAt || '')}
          />
        </div>
      )}

      <div className="rounded-2xl border bg-white p-4 shadow">
        <div className="mb-3 flex items-center justify-between">
          <h2 className="text-lg font-extrabold text-emerald-700">
            {product.type === ProductType.MANITO ? '교류 희망가' : '구매 희망가'}
          </h2>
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

        {/* 품절 상품 알림 */}
        {product.boolSold && (
          <div className="mb-4">
            <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-center">
              <div className="text-sm font-medium text-red-800">
                🔴 이{' '}
                {product.type === ProductType.MANITO
                  ? '교류는 성사 완료되었습니다'
                  : '구매는 성사 완료되었습니다'}
              </div>
              <div className="mt-1 text-xs text-red-600">
                {product.type === ProductType.MANITO
                  ? '더 이상 교류 희망가를 제시할 수 없습니다'
                  : '더 이상 구매 희망가를 제시할 수 없습니다'}
              </div>
            </div>
          </div>
        )}

        {/*희망가 입력 + 버튼 UI 개선 */}
        {!isOwner && onSubmitDeposit && !product.boolSold && (
          <div className="mb-4">
            <div className="mt-2 grid grid-cols-1 gap-2 sm:grid-cols-[1fr_auto]">
              {/* 입력 + 단위 배지 */}
              <div className="flex items-stretch gap-2">
                <InputText
                  id="price"
                  type="number"
                  size="lg"
                  placeholder="예: 500"
                  value={depositPrice}
                  inputMode="numeric"
                  // 숫자만 유지 (소수/음수 제거)
                  onChange={(e) => {
                    const v = e.target.value.replace(/[^\d]/g, '');
                    setDepositPrice(v);
                  }}
                  disabled={submitting}
                  className="w-full"
                />
                <div className="text-base font-extrabold text-emerald-700">
                  <span className="font-bold">ssal</span>
                </div>
              </div>

              {/* 버튼 */}
              <Button
                onClick={handleSubmitDeposit}
                size="lg"
                variant="primary"
                disabled={!isValidPrice || submitting}
                className="sm:min-w-[120px]"
              >
                {submitting ? '제출 중...' : '희망가 제시'}
              </Button>
            </div>
          </div>
        )}

        <DepositList
          items={deposits}
          loading={loading}
          onSellTo={onSellTo}
          onCancelDeposit={onCancelDeposit}
          currentUserId={currentUserId}
          isOwner={isOwner}
          isSoldOut={product.boolSold}
          productType={product.type as 'ITEM' | 'MANITO'}
        />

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
          <h2 className="text-lg font-extrabold text-emerald-700">
            유사 {product.type === ProductType.MANITO ? '교류' : '상품'} 조회
          </h2>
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
          <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5">
            {similarProducts.map((p) => (
              <ProductCard
                key={p.productId}
                name={p.name}
                text={p.text}
                price={p.price}
                images={p.images}
                onClick={() => handleProductClick(p.productId)}
                compact={true}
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
