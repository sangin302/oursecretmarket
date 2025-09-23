// src/features/news/components/NewsFilters.tsx
import { Filter } from 'lucide-react';
import type { NewsFilter, NewsCategory } from '../types/news.models';

// 카테고리 관련 상수와 함수들
const CATEGORY_LABELS: Record<NewsCategory, string> = {
  all: '전체',
  SECURITIES: '증권',
  REAL_ESTATES: '부동산',
  ECONOMIES: '경제',
};

const CATEGORY_BASE_CLASSES: Record<NewsCategory, string> = {
  all: 'bg-slate-100 text-slate-700 border-slate-200',
  SECURITIES: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  REAL_ESTATES: 'bg-orange-50 text-orange-700 border-orange-200',
  ECONOMIES: 'bg-blue-50 text-blue-700 border-blue-200',
};

interface CategoryChipOptions {
  active?: boolean;
  interactive?: boolean;
}

function getCategoryChipClasses(category: NewsCategory, options: CategoryChipOptions = {}): string {
  const { active = false, interactive = false } = options;
  const base =
    'inline-flex items-center rounded-full border px-3 py-1 text-xs font-semibold transition-all';
  const colorClasses = CATEGORY_BASE_CLASSES[category];

  if (active) {
    return [
      base,
      'bg-brand-main-500 text-white border-brand-main-500 shadow-sm',
      interactive
        ? 'cursor-pointer hover:shadow-md focus-visible:outline-none focus-visible:ring focus-visible:ring-brand-main-300 focus-visible:ring-offset-1'
        : 'cursor-default',
    ].join(' ');
  }

  return [
    base,
    colorClasses,
    interactive
      ? 'cursor-pointer hover:-translate-y-0.5 hover:shadow-sm focus-visible:outline-none focus-visible:ring focus-visible:ring-blue-300 focus-visible:ring-offset-1'
      : 'cursor-default',
  ].join(' ');
}

interface Props {
  filter: NewsFilter; // { category: NewsCategory | null; sortBy: ...; timeRange: ... }
  onFilterChange: (filter: NewsFilter) => void;
}
export function NewsFilters({ filter, onFilterChange }: Props) {
  const categories: NewsCategory[] = ['all', 'SECURITIES', 'REAL_ESTATES', 'ECONOMIES'];

  return (
    <div className="mb-6 rounded-lg border bg-white p-4 shadow-sm">
      <div className="mb-4 flex items-center gap-2">
        <Filter className="h-5 w-5 text-gray-600" />
        <h3 className="font-medium">카테고리</h3>
      </div>

      <div className="mb-4">
        <div className="flex flex-wrap gap-2">
          {categories.map((value) => {
            const active = filter.category === value;
            return (
              <button
                key={value}
                type="button"
                aria-pressed={active}
                onClick={() => onFilterChange({ ...filter, category: value })}
                className={getCategoryChipClasses(value, { active, interactive: true })}
              >
                {CATEGORY_LABELS[value] ?? value}
              </button>
            );
          })}
        </div>
      </div>
    </div>
  );
}
