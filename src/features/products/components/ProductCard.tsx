// src/features/products/components/ProductCard.tsx
import React from 'react';
import clsx from 'clsx';
import logoImage from '../../../assets/logo.png';

export type ProductCardProps = {
  id?: string;
  name: string;
  text?: string;
  price: number;
  images?: string[] | string;
  className?: string;
  currency?: string;
  onClick?: () => void; // 전체 카드 클릭(상세로)
  isAds?: boolean;
  onPrefetch?: () => void;
  boolSold?: boolean;
  type?: 'ITEM' | 'MANITO';
  compact?: boolean; // 더 컴팩트한 표시용
};

const formatPrice = (n: number) => n.toLocaleString('ko-KR');

export const ProductCard: React.FC<ProductCardProps> = ({
  name,
  text,
  price,
  images,
  className,
  currency = 'ssal',
  onClick,
  isAds = false,
  onPrefetch,
  boolSold = false,
  type = 'ITEM',
  compact = false,
}) => {
  const cover = images?.[0];
  const soldLabel = type === 'ITEM' ? '품절' : '매칭';
  const isSoldOut = boolSold && !isAds;

  return (
    <article
      tabIndex={isSoldOut ? -1 : 0}
      onClick={isSoldOut ? undefined : onClick}
      onMouseEnter={() => !isSoldOut && onPrefetch?.()}
      onFocus={() => !isSoldOut && onPrefetch?.()}
      className={clsx(
        'group relative overflow-hidden rounded-lg border bg-white',
        'transition-all duration-200 ease-out',
        !isSoldOut && 'hover:-translate-y-0.5 hover:shadow-xl',
        'border-gray-200 focus:outline-none focus:ring-2 focus:ring-emerald-300',
        !isSoldOut && 'hover:border-emerald-200',
        !isSoldOut && onClick && 'cursor-pointer',
        isSoldOut && 'cursor-not-allowed opacity-60 grayscale',
        className,
      )}
    >
      {/* 이미지 */}
      <div className="relative flex aspect-[4/3] w-full items-center justify-center overflow-hidden bg-gray-50">
        {isAds && (
          <span className="absolute left-2 top-2 select-none rounded-full bg-amber-500 px-2 py-0.5 text-[10px] font-extrabold tracking-wide text-white shadow ring-1 ring-amber-400/60">
            광고
          </span>
        )}

        {isSoldOut && (
          <span className="absolute right-2 top-2 select-none rounded-full bg-gray-500 px-2 py-0.5 text-[10px] font-extrabold tracking-wide text-white shadow ring-1 ring-gray-400/60">
            {soldLabel}
          </span>
        )}

        {cover ? (
          <img
            src={cover}
            alt={name}
            loading="lazy"
            className="h-full w-full object-cover transition-transform duration-300 group-hover:scale-105"
          />
        ) : (
          <img src={logoImage} alt="logoImage" />
        )}
      </div>

      {/* 본문 */}
      <div className={clsx('space-y-1', compact ? 'p-2' : 'p-3', isAds && 'bg-orange-100')}>
        <h3
          className={clsx(
            compact ? 'line-clamp-2 text-xs' : 'truncate',
            'font-semibold',
            isAds ? 'text-neutral-900' : 'text-gray-900',
          )}
          title={name}
        >
          {name}
        </h3>
        {text && compact && (
          <p className="line-clamp-1 text-xs text-gray-500" title={text}>
            {text}
          </p>
        )}
        {text && !compact && (
          <p className="truncate text-sm text-gray-500" title={text}>
            {text}
          </p>
        )}
        <p className={clsx('font-bold text-neutral-500', compact ? 'text-xs' : 'text-sm')}>
          {formatPrice(price)}
          {currency && (
            <span className={clsx('ml-1', isAds ? 'text-amber-500' : 'text-emerald-600')}>
              {currency}
            </span>
          )}
        </p>
      </div>
    </article>
  );
};

export default ProductCard;
