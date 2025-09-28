import clsx from 'clsx';

type AdCardProps = {
  name: string;
  price: number;
  imageUrl?: string;
  adTier: 'premium' | 'basic' | string;
  seller?: { nickname?: string; grade?: number; className?: string };
  onClick?: () => void;
};

function formatMoney(n: number) {
  return n.toLocaleString('ko-KR');
}

export const AdCard: React.FC<AdCardProps> = ({
  name,
  price,
  imageUrl,
  adTier,
  seller,
  onClick,
}) => {
  const tierClass =
    adTier === 'premium'
      ? 'from-amber-400 via-yellow-300 to-orange-300'
      : 'from-slate-200 via-slate-100 to-white';

  return (
    <article
      aria-label="스폰서 광고"
      className={clsx(
        'relative overflow-hidden rounded-2xl border shadow-sm',
        'bg-gradient-to-br',
        tierClass,
      )}
      onClick={onClick}
      role="button"
      tabIndex={0}
      onKeyDown={(e) => e.key === 'Enter' && onClick?.()}
    >
      {/* AD 리본 */}
      <div className="pointer-events-none absolute left-3 top-3 select-none rounded-full bg-black/70 px-2 py-1 text-[10px] font-bold tracking-wider text-white">
        AD
      </div>

      <div className="flex gap-4 p-4">
        <div className="h-24 w-24 flex-shrink-0 overflow-hidden rounded-xl bg-white/70">
          {imageUrl ? (
            <img src={imageUrl} alt={name} className="h-full w-full object-cover" />
          ) : (
            <div className="grid h-full w-full place-items-center text-2xl">🛍️</div>
          )}
        </div>

        <div className="min-w-0 flex-1">
          <div className="mb-1 text-xs font-extrabold text-black/60">스폰서</div>
          <h3 className="truncate text-lg font-extrabold text-black">{name}</h3>
          <div className="mt-1 text-base font-extrabold text-emerald-700">
            {formatMoney(price)} <span className="font-bold">ssal</span>
          </div>

          {seller?.nickname && (
            <div className="mt-1 truncate text-xs text-black/60">
              판매자: {seller.nickname}
              {seller.className ? ` · ${seller.className}` : ''}
              {Number.isFinite(seller.grade) ? ` · ${seller.grade}학년` : ''}
            </div>
          )}

          {/* 티어 뱃지 */}
          <div className="mt-2 inline-flex items-center rounded-full bg-black/10 px-2 py-0.5 text-[11px] font-bold uppercase text-black/70">
            {adTier}
          </div>
        </div>
      </div>
    </article>
  );
};
