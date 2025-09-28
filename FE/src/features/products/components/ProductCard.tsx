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
  // images가 string | string[] 모두 가능한 경우 안전 처리
  const cover = typeof images === 'string' ? images : Array.isArray(images) ? images[0] : undefined;

  const soldLabel = type === 'ITEM' ? '판매 완료' : '교류 완료';
  const isSoldOut = boolSold && !isAds;

  // 배지 공통 스타일(크기 키움)
  const badgeBase =
    'select-none rounded-full px-3 py-1 md:px-3.5 md:py-1.5 text-sm md:text-base font-extrabold tracking-wide shadow ring-1';
  const badgeAds = 'bg-amber-500 text-white ring-amber-400/60';
  const badgeSold = 'bg-gray-600 text-white ring-gray-400/60';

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
        {isAds && <span className={clsx('absolute left-2 top-2', badgeBase, badgeAds)}>광고</span>}

        {isSoldOut && (
          <span className={clsx('absolute right-2 top-2', badgeBase, badgeSold)}>{soldLabel}</span>
        )}

        {cover ? (
          <img
            src={cover}
            alt={name}
            loading="lazy"
            className="h-full w-full object-cover transition-transform duration-300 group-hover:scale-105"
          />
        ) : (
          <img
            src={logoImage}
            alt="logo"
            className="h-full w-full object-contain p-6 opacity-70"
            loading="lazy"
          />
        )}
      </div>

      {/* 본문 */}
      <div className={clsx('space-y-1 p-3', isAds && 'bg-orange-100/60')}>
        <h3
          className={clsx('truncate font-semibold', isAds ? 'text-neutral-900' : 'text-gray-900')}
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

        <p className="text-sm font-bold text-neutral-500">
          {formatPrice(price)}
          {currency && (
            <span className={clsx('ml-1', isAds ? 'text-amber-600' : 'text-emerald-600')}>
              {currency}
            </span>
          )}
        </p>
      </div>
    </article>
  );
};

export default ProductCard;
