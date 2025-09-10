// src/features/products/components/ProductCard.tsx
import React from 'react';
import clsx from 'clsx';

export type ProductCardProps = {
  id?: string;
  name: string;
  text?: string;
  price: number;
  imageUrl?: string[] | null; // 첫 번째 이미지를 사용
  className?: string;
  currency?: string;
  onClick?: () => void; // 카드 클릭 액션(상세로 이동 등)
};

const formatPrice = (n: number) => n.toLocaleString('ko-KR');

export const ProductCard: React.FC<ProductCardProps> = ({
  name,
  text,
  price,
  imageUrl,
  className,
  currency = 'ssal',
  onClick,
}) => {
  const cover = imageUrl?.[0];

  return (
    <article
      className={clsx(
        'group overflow-hidden rounded-lg border bg-white transition hover:shadow-lg',
        onClick && 'cursor-pointer',
        className,
      )}
      onClick={onClick}
    >
      {/* 이미지 영역 */}
      <div className="flex aspect-[4/3] w-full items-center justify-center bg-gray-50">
        {cover ? (
          <img src={cover} alt={name} className="h-full w-full object-contain" loading="lazy" />
        ) : (
          <span className="text-sm text-gray-400">이미지 없음</span>
        )}
      </div>

      {/* 본문 */}
      <div className="space-y-1 p-3">
        <h3 className="truncate font-semibold text-gray-900">{name}</h3>
        {text && <p className="truncate text-sm text-gray-500">{text}</p>}
        <p className="font-bold text-emerald-600">
          {formatPrice(price)}
          {currency && <span className="ml-0.5 text-emerald-600">{currency}</span>}
        </p>
      </div>
    </article>
  );
};

export default ProductCard;
