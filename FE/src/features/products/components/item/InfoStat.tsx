// src/features/products/components/item-detail/InfoStat.tsx
import clsx from 'clsx';

export default function InfoStat({
  label,
  value,
  strong = false,
}: {
  label: string;
  value: string;
  strong?: boolean;
}) {
  return (
    <div className="rounded-xl border bg-white p-4 shadow">
      <div className="text-sm text-neutral-500">{label}</div>
      <div
        className={clsx(
          'font-semibold text-neutral-900',
          strong && 'font-extrabold text-brand-main-700',
        )}
      >
        {value}
      </div>
    </div>
  );
}
