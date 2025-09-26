// src/features/products/components/item-detail/DepositList.tsx
import clsx from 'clsx';
import type { DepositItem } from '../../types/products.model';
import { formatPrice } from '../../utils/formatters';
import { Button } from '../../../../components/atoms/Button';

type DepositListProps = {
  items: DepositItem[];
  loading?: boolean;
  currentUserId?: string;
  isOwner?: boolean;
  isSoldOut?: boolean;
  productType?: 'ITEM' | 'MANITO';
  onSellTo?: (depositId: string) => void;
  onCancelDeposit?: (depositId: string) => void;
};

export default function DepositList({
  items,
  loading,
  currentUserId,
  isOwner,
  isSoldOut = false,
  productType = 'ITEM',
  onSellTo,
  onCancelDeposit,
}: DepositListProps) {
  const ROWS = 3;
  const display: any[] = [...items.slice(0, ROWS)];
  return (
    <div className="grid grid-rows-3 gap-3">
      {display.map((d, idx) =>
        d ? (
          <div
            key={d.depositId}
            className="flex h-16 items-center rounded-2xl border border-emerald-200 bg-emerald-50/70 p-2 pl-3"
          >
            <div className="flex items-center gap-2">
              <div className="h-8 w-8 overflow-hidden rounded-full bg-white">
                {d.imageUrl ? (
                  <img
                    src={d.imageUrl}
                    alt={`${d.nickname}의 프로필`}
                    className="h-full w-full object-cover"
                  />
                ) : (
                  <div className="grid h-full w-full place-items-center text-neutral-400">
                    <svg className="h-4 w-4" fill="currentColor" viewBox="0 0 20 20">
                      <path
                        fillRule="evenodd"
                        d="M10 9a3 3 0 100-6 3 3 0 000 6zm-7 9a7 7 0 1114 0H3z"
                        clipRule="evenodd"
                      />
                    </svg>
                  </div>
                )}
              </div>
              <div className="text-sm font-semibold text-emerald-800">{d.nickname}</div>
            </div>

            <div className="mx-3 flex-1 rounded-full bg-emerald-100 py-2 text-center text-base font-extrabold text-emerald-700">
              {formatPrice(d.price)} ssal
            </div>

            <div className="mr-2 hidden text-xs text-emerald-800/70 sm:block">
              {new Date(d.createdAt).toLocaleString('ko-KR')}
            </div>

            <div className="flex w-20 justify-end">
              {/* 마니또는 여러 명과 거래 가능, 일반 상품은 품절 시 거래 불가 */}
              {(productType === 'MANITO' || !isSoldOut) &&
              isOwner &&
              d.userId !== Number(currentUserId) ? (
                <Button
                  onClick={() => {
                    if (onSellTo) {
                      void onSellTo(String(d.depositId));
                    }
                  }}
                  size="xs"
                  variant="primary"
                >
                  {productType === 'MANITO' ? '교류하기' : '판매하기'}
                </Button>
              ) : (productType === 'MANITO' || !isSoldOut) &&
                !isOwner &&
                d.userId === Number(currentUserId) ? (
                <Button
                  onClick={() => {
                    if (onCancelDeposit) {
                      void onCancelDeposit(String(d.depositId));
                    }
                  }}
                  size="xs"
                  variant="error"
                >
                  취소
                </Button>
              ) : isSoldOut && d.userId === Number(currentUserId) ? (
                <div className="text-xs text-gray-500">
                  {productType === 'MANITO' ? '교류 완료' : '판매 완료'}
                </div>
              ) : (
                <div className="w-16" />
              )}
            </div>
          </div>
        ) : (
          <div
            key={`placeholder-${idx}`}
            className="h-16 overflow-hidden rounded-2xl border border-emerald-200 bg-emerald-50/40"
          >
            <div
              className={clsx(
                'h-full w-full rounded-2xl',
                loading ? 'animate-pulse bg-emerald-100/60' : 'bg-transparent',
              )}
            />
          </div>
        ),
      )}
    </div>
  );
}
