// src/features/news/constants/news.constants.ts
import { NewsCategory } from '../types/enum/news.category.enum';

// 카테고리 관련 상수
export const CATEGORY_LABELS: Record<NewsCategory | 'all', string> = {
  all: '전체',
  [NewsCategory.ALL]: '전체',
  [NewsCategory.SECURITIES]: '증권',
  [NewsCategory.REAL_ESTATES]: '부동산',
  [NewsCategory.ECONOMIES]: '경제',
};

export const CATEGORY_BASE_CLASSES: Record<NewsCategory | 'all', string> = {
  all: 'bg-slate-100 text-slate-700 border-slate-200',
  [NewsCategory.ALL]: 'bg-slate-100 text-slate-700 border-slate-200',
  [NewsCategory.SECURITIES]: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  [NewsCategory.REAL_ESTATES]: 'bg-orange-50 text-orange-700 border-orange-200',
  [NewsCategory.ECONOMIES]: 'bg-blue-50 text-blue-700 border-blue-200',
};

export interface CategoryChipOptions {
  active?: boolean;
  interactive?: boolean;
}

export function getCategoryChipClasses(
  category: NewsCategory | 'all',
  options: CategoryChipOptions = {},
): string {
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
