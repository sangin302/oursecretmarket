// src/features/news/components/NewsFilters.tsx
import { Filter } from 'lucide-react';
import type { NewsFilter } from '../types/news.models';
import { NewsCategory } from '../types/enum/news.category.enum';
import { CATEGORY_LABELS, getCategoryChipClasses } from '../constants/news.constants';

interface Props {
  filter: NewsFilter; // { category: NewsCategory | null; sortBy: ...; timeRange: ... }
  onFilterChange: (filter: NewsFilter) => void;
}
export function NewsFilters({ filter, onFilterChange }: Props) {
  const categories: (NewsCategory | 'all')[] = [
    'all',
    NewsCategory.SECURITIES,
    NewsCategory.REAL_ESTATES,
    NewsCategory.ECONOMIES,
  ];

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
