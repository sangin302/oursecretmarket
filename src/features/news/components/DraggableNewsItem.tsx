import { useDrag } from 'react-dnd';
import { Clock, TrendingUp, ExternalLink } from 'lucide-react';
import { motion } from 'framer-motion';
import type { NewsArticle } from '../types/news.models';
import { Card, CardContent } from '../../../components/blocks/Card';
import ImageWithFallback from './ImageWithFallback';
import { useRef } from 'react';

// 카테고리 관련 상수와 함수들
const CATEGORY_LABELS: Record<string, string> = {
  all: '전체',
  SECURITIES: '증권',
  REAL_ESTATES: '부동산',
  ECONOMIES: '경제',
};

const CATEGORY_BASE_CLASSES: Record<string, string> = {
  all: 'bg-slate-100 text-slate-700 border-slate-200',
  SECURITIES: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  REAL_ESTATES: 'bg-orange-50 text-orange-700 border-orange-200',
  ECONOMIES: 'bg-blue-50 text-blue-700 border-blue-200',
};

function getCategoryChipClasses(category: string, options: { interactive?: boolean } = {}): string {
  const { interactive = false } = options;
  const base =
    'inline-flex items-center rounded-full border px-3 py-1 text-xs font-semibold transition-all';
  const colorClasses =
    CATEGORY_BASE_CLASSES[category] ?? 'bg-gray-100 text-gray-700 border-gray-200';

  return [
    base,
    colorClasses,
    interactive
      ? 'cursor-pointer hover:-translate-y-0.5 hover:shadow-sm focus-visible:outline-none focus-visible:ring focus-visible:ring-blue-300 focus-visible:ring-offset-1'
      : 'cursor-default',
  ].join(' ');
}

function getCategoryLabel(category: string | undefined): string {
  if (!category) return '기타';
  return CATEGORY_LABELS[category] ?? String(category);
}

interface Props {
  article: NewsArticle;
  index: number;
  isFavorite?: boolean;
}

export function DraggableNewsItem({ article, index, isFavorite = false }: Props) {
  const panelRef = useRef<HTMLDivElement>(null);
  const dragAreaRef = useRef<HTMLDivElement>(null);

  const [{ isDragging }, drag] = useDrag(() => ({
    type: 'news-article',
    item: { article, index },
    collect: (monitor) => ({ isDragging: monitor.isDragging() }),
  }));

  // 드래그 영역을 특정 요소에만 적용
  drag(dragAreaRef);

  const formatTimeAgo = (dateString: string) => {
    const date = new Date(dateString);
    const diff = Math.floor((Date.now() - date.getTime()) / 60000);
    if (diff < 60) return `${diff}분 전`;
    if (diff < 1440) return `${Math.floor(diff / 60)}시간 전`;
    return `${Math.floor(diff / 1440)}일 전`;
  };

  const getImageUrl = () => article.imageUrl || '';
  const getPublishedDate = () => article.newsDate || article.publishedAt || article.createdAt;
  const getSource = () => article.source || '뉴스';

  const handleReadClick = (e: React.MouseEvent) => {
    e.stopPropagation();
    if (article.newsUrl) {
      try {
        new URL(article.newsUrl);
        window.open(article.newsUrl, '_blank', 'noopener,noreferrer');
      } catch (error) {
        console.warn('유효하지 않은 URL:', article.newsUrl, error);
        alert('유효하지 않은 뉴스 링크입니다.');
      }
    } else {
      console.warn('뉴스 URL이 없습니다:', article.title);
      alert('뉴스 링크를 찾을 수 없습니다.');
    }
  };

  return (
    <motion.div
      ref={panelRef}
      animate={{ opacity: isDragging ? 0.5 : 1, scale: isDragging ? 0.96 : 1 }}
      transition={{ duration: 0.2 }}
      className="relative"
    >
      <Card
        className={`overflow-hidden border transition-all duration-200 hover:shadow-md ${
          isFavorite ? 'border-brand-main-300 bg-brand-main-50' : 'border-gray-200'
        }`}
      >
        <CardContent className="p-3">
          <div className="flex items-center gap-3">
            {/* 드래그 가능한 영역 (왼쪽 + 이미지) */}
            <div
              ref={dragAreaRef}
              className="flex flex-1 cursor-grab items-center gap-3 active:cursor-grabbing"
            >
              <div className="relative grid h-20 w-24 flex-shrink-0 place-items-center self-center overflow-hidden rounded-md bg-gray-100">
                <ImageWithFallback
                  src={getImageUrl()}
                  alt={article.title}
                  className="h-full w-full object-cover object-center"
                  wrapperClassName="block h-full w-full"
                  placeholderBgClassName="bg-gray-100"
                  fallback={<span className="text-xs font-medium text-gray-400">이미지 없음</span>}
                  showSkeleton={false}
                />
              </div>

              <div className="min-w-0 flex-1 space-y-2">
                <div className="flex items-center gap-2">
                  <span
                    className={getCategoryChipClasses(article.category, { interactive: false })}
                  >
                    {getCategoryLabel(article.category)}
                  </span>
                  {article.isBreaking && (
                    <span className="inline-flex items-center rounded-full bg-red-600 px-2 py-0.5 text-xs font-semibold text-white">
                      속보
                    </span>
                  )}
                  {article.isCrucial && (
                    <span className="inline-flex items-center gap-1 rounded-full bg-amber-500 px-2 py-0.5 text-xs font-semibold text-white">
                      <TrendingUp className="h-3 w-3" /> 주요
                    </span>
                  )}
                </div>

                <div className="flex items-start gap-2">
                  <h3 className="line-clamp-2 flex-1 text-sm font-medium text-gray-900">
                    {article.title}
                  </h3>
                  {isFavorite && (
                    <span className="text-brand-main-600" title="즐겨찾기">
                      ⭐
                    </span>
                  )}
                </div>

                <div className="flex items-center justify-between text-xs text-gray-500">
                  <span className="truncate">{getSource()}</span>
                  <div className="flex items-center gap-2">
                    <span className="flex items-center gap-1">
                      <Clock className="h-3 w-3" />
                      {formatTimeAgo(getPublishedDate())}
                    </span>
                  </div>
                </div>
              </div>
            </div>

            {/* 본문 보기 버튼 영역 (오른쪽) */}
            <div className="flex items-center">
              <button
                onClick={handleReadClick}
                className="group flex items-center gap-1.5 rounded-full bg-brand-main-500 px-3 py-2 text-xs font-semibold text-white shadow-md transition-all duration-200 hover:scale-105 hover:bg-brand-main-700 hover:shadow-lg focus:outline-none focus:ring-2 focus:ring-brand-main-500 focus:ring-offset-2"
                title="뉴스 원문 보기"
              >
                <ExternalLink className="h-3 w-3 transition-transform group-hover:translate-x-0.5" />
                본문 보기
              </button>
            </div>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}
