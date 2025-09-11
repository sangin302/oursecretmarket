// src/features/products/components/ProductCard.tsx
import React from 'react';
import clsx from 'clsx';
import logoImage from '../../../assets/logo.png';

export type ProductCardProps = {
  id?: string;
  name: string;
  text?: string;
  price: number;
  imageUrl?: string[] | null; // 첫 번째 이미지를 사용
  className?: string;
  currency?: string;
  onClick?: () => void; // 카드 클릭 액션(상세로 이동 등)
  isAds?: boolean;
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
  isAds = false,
}) => {
  const cover = imageUrl?.[0];

  return (
    <article
      className={clsx(
        'group relative overflow-hidden rounded-lg border bg-white transition hover:shadow-lg', // ✅ relative 추가(배지 위치)
        onClick && 'cursor-pointer',
        className,
      )}
      onClick={onClick}
    >
      {/* 이미지 영역 */}
      <div className="relative flex aspect-[4/3] w-full items-center justify-center bg-gray-50">
        {/* 광고 배지 (왼쪽 상단) */}
        {isAds && (
          <span
            aria-label="광고"
            className="absolute left-2 top-2 select-none rounded-full bg-amber-500 px-2 py-0.5 text-[10px] font-extrabold tracking-wide text-white shadow ring-1 ring-amber-400/60"
          >
            광고
          </span>
        )}

        {cover ? (
          <img src={cover} alt={name} className="h-full w-full object-cover" loading="lazy" />
        ) : (
          <img src={logoImage} alt="logoImage" />
        )}
      </div>

      {/* 본문 */}
      {/* 광고인 경우에는 본문의 색상을 변경 */}
      <div className={clsx('space-y-1 p-3', isAds ? 'bg-orange-100' : '')}>
        <h3
          className={clsx('truncate font-semibold', isAds ? 'text-neutral-900' : 'text-gray-900')}
        >
          {name}
        </h3>

        {text && <p className="text-gray-500">{text}</p>}

        <p className="font-bold text-neutral-500">
          {formatPrice(price)}
          {currency && (
            <span className={clsx(isAds ? 'text-amber-500' : 'text-brand-main-400')}>
              {' '}
              {currency}
            </span>
          )}
        </p>
      </div>
    </article>
  );
};

export default ProductCard;
