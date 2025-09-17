// src/features/news/components/NewsFilters.tsx
import { Filter } from 'lucide-react';
import type { NewsFilter, NewsCategory } from '../types/News';

interface Props {
  filter: NewsFilter; // { category: NewsCategory | null; sortBy: ...; timeRange: ... }
  onFilterChange: (filter: NewsFilter) => void;
}
export function NewsFilters({ filter, onFilterChange }: Props) {
  const categories: { value: NewsCategory; label: string; color: string }[] = [
    { value: 'all' as NewsCategory, label: '전체', color: 'bg-gray-100 text-gray-800' },
    { value: 'SECURITIES' as NewsCategory, label: '증권', color: 'bg-green-100 text-green-800' },
    {
      value: 'REAL_ESTATES' as NewsCategory,
      label: '부동산',
      color: 'bg-orange-100 text-orange-800',
    },
    { value: 'ECONOMIES' as NewsCategory, label: '경제', color: 'bg-blue-100 text-blue-800' },
  ];

  return (
    <div className="mb-6 rounded-lg border bg-white p-4 shadow-sm">
      <div className="mb-4 flex items-center gap-2">
        <Filter className="h-5 w-5 text-gray-600" />
        <h3 className="font-medium">카테고리</h3>
      </div>

      <div className="mb-4">
        <h4 className="mb-2 text-xs font-medium text-gray-700">카테고리</h4>
        <div className="flex flex-wrap gap-2">
          {categories.map((cat) => {
            const active = filter.category === cat.value;
            return (
              <button
                key={cat.value}
                type="button"
                aria-pressed={active}
                onClick={() =>
                  onFilterChange({ ...filter, category: cat.value })
                }
                className={[
                  'cursor-pointer rounded-full px-3 py-1 text-xs font-semibold transition-all',
                  active
                    ? 'bg-blue-600 text-white ring-2 ring-blue-600/20'
                    : cat.color + ' hover:brightness-95',
                ].join(' ')}
              >
                {cat.label}
              </button>
            );
          })}
        </div>
      </div>
    </div>
  );
}
