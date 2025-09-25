// src/features/products/components/item-detail/DepositList.tsx
import clsx from 'clsx';
import type { Deposit } from '../../types/products.model';
import { formatPrice } from '../../utils/formatters';
import { Button } from '../../../../components/atoms/Button';

type DepositListProps = {
  items: (Deposit & { userId?: number })[];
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
  const display: ((Deposit & { userId?: number }) | null)[] = [...items.slice(0, ROWS)];
  while (display.length < ROWS) display.push(null);

  return (
    <div className="grid grid-rows-3 gap-3">
      {display.map((d, idx) =>
        d ? (
          <div
            key={d.id}
            className="flex h-16 items-center rounded-2xl border border-emerald-200 bg-emerald-50/70 p-2 pl-3"
          >
            <div className="flex items-center gap-2">
              <div className="grid h-8 w-8 place-items-center rounded-full bg-white text-neutral-400">
                ??
              </div>
              <div className="text-sm font-semibold text-emerald-800">{d.nickname}</div>
            </div>

            <div className="mx-3 flex-1 rounded-full bg-emerald-100 py-2 text-center text-base font-extrabold text-emerald-700">
              {formatPrice(d.amount)} ssal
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
                      void onSellTo(String(d.id));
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
                      void onCancelDeposit(String(d.id));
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
              ) : d.processed ? (
                <div className="text-xs text-emerald-600">
                  {productType === 'MANITO' ? '교류됨' : '판매됨'}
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
