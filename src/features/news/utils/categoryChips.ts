import type { NewsCategory } from '../types/News';

export const CATEGORY_LABELS: Record<NewsCategory, string> = {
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

export function getCategoryChipClasses(
  category: NewsCategory | string,
  options: CategoryChipOptions = {},
): string {
  const { active = false, interactive = false } = options;
  const base =
    'inline-flex items-center rounded-full border px-3 py-1 text-xs font-semibold transition-all';
  const colorClasses =
    CATEGORY_BASE_CLASSES[category as NewsCategory] ?? 'bg-gray-100 text-gray-700 border-gray-200';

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

export function getCategoryLabel(category: NewsCategory | string | undefined): string {
  if (!category) return '기타';
  return CATEGORY_LABELS[category as NewsCategory] ?? String(category);
}
