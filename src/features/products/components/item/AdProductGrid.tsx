// src/features/products/components/item/AdProductGrid.tsx
import { useNavigate } from 'react-router-dom';
import { useCallback } from 'react';
import type { AdvertisementProduct } from '../../types/products.model';
import { ProductCard } from '../ProductCard';

interface AdProductGridProps {
  products: AdvertisementProduct[];
  loading?: boolean;
  type?: 'ITEM' | 'MANITO';
}

export default function AdProductGrid({ products, loading, type = 'ITEM' }: AdProductGridProps) {
  const navigate = useNavigate();

  const handleProductClick = useCallback(
    (productId: number) => {
      if (typeof productId === 'number' && !isNaN(productId)) {
        const basePath = type === 'MANITO' ? '/products/manito' : '/products/item';
        navigate(`${basePath}/${productId}`);
      } else {
        console.error('Invalid productId:', productId);
      }
    },
    [navigate, type],
  );
  if (loading) {
    return (
      <div className="mb-6">
        <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
          {[...Array(4)].map((_, idx) => (
            <div key={idx} className="aspect-square animate-pulse rounded-2xl bg-gray-200" />
          ))}
        </div>
      </div>
    );
  }
  // 광고가 없으면 표시하지 않음
  if (!products.length) {
    return null;
  }

  // 광고 상품이 4개 미만인 경우 빈 슬롯 계산
  const maxAds = 4;
  const emptySlots = Math.max(0, maxAds - products.length);

  return (
    <div className="mb-6">
      <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
        {/* 실제 광고 상품들 (최대 4개) */}
        {products.slice(0, maxAds).map((product) => (
          <ProductCard
            key={product.productId}
            name={product.name}
            price={product.price}
            images={product.thumbnailImage ? [product.thumbnailImage] : []}
            onClick={() => handleProductClick(product.productId)}
            isAds={true}
            type={type}
            compact={true}
          />
        ))}

        {/* 빈 슬롯에 "아직 광고가 없습니다" 카드 표시 */}
        {Array.from({ length: emptySlots }).map((_, index) => (
          <div
            key={`empty-${index}`}
            className="flex aspect-square flex-col items-center justify-center rounded-2xl border-2 border-dashed border-gray-300 bg-gray-50 p-4"
          >
            <div className="mb-2 text-2xl">📢</div>
            <div className="text-center text-xs font-medium text-gray-500">
              아직 광고가
              <br />
              없습니다
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
