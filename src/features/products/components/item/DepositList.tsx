// src/features/products/components/item-detail/DepositList.tsx
import clsx from 'clsx';
import type { Deposit } from '../../hooks/useDepositsPagination';
import { formatPrice } from '../../utils/formatters';

export default function DepositList({
  items,
  onSellTo,
  loading,
}: {
  items: Deposit[];
  onSellTo: (id: string) => void;
  loading?: boolean;
}) {
  const ROWS = 3;
  const display: (Deposit | null)[] = [...items.slice(0, ROWS)];
  while (display.length < ROWS) display.push(null);

  return (
    <div className="grid grid-rows-3 gap-3">
      {display.map((d, idx) =>
        d ? (
          <div
            key={d.id}
            className="flex h-16 items-center justify-between rounded-2xl border border-emerald-200 bg-emerald-50/70 p-2 pl-3"
          >
            <div className="flex items-center gap-2">
              <div className="grid h-8 w-8 place-items-center rounded-full bg-white text-neutral-400">
                👤
              </div>
              <div className="text-sm font-semibold text-emerald-800">{d.nickname}</div>
            </div>

            <div className="mx-3 flex-1 rounded-full bg-emerald-100 py-2 text-center text-base font-extrabold text-emerald-700">
              {formatPrice(d.amount)}
            </div>

            <div className="mr-2 hidden text-xs text-emerald-800/70 sm:block">
              {new Date(d.createdAt).toLocaleString('ko-KR')}
            </div>

            <button
              onClick={() => onSellTo(d.id)}
              className="rounded-full bg-emerald-500 px-4 py-2 text-xs font-extrabold text-white shadow-md hover:brightness-95"
            >
              판매하기
            </button>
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
