import { useDrag } from 'react-dnd';
import { Clock, Eye, TrendingUp } from 'lucide-react'; // <- GripVertical 제거
import { motion } from 'framer-motion';
import type { NewsArticle } from '../types/News';
import { Card, CardContent } from '../../../components/blocks/Card';
import ImageWithFallback from './ImageWithFallback';
import { getCategoryChipClasses, getCategoryLabel } from '../utils/categoryChips';
import { useRef } from 'react';

interface Props {
  article: NewsArticle;
  index: number;
  isFavorite?: boolean;
}

export function DraggableNewsItem({ article, index, isFavorite = false }: Props) {
  const panelRef = useRef<HTMLDivElement>(null);
  const [{ isDragging }, drag] = useDrag(() => ({
    type: 'news-article',
    item: { article, index },
    collect: (monitor) => ({ isDragging: monitor.isDragging() }),
  }));
  drag(panelRef);

  const formatTimeAgo = (dateString: string) => {
    const date = new Date(dateString);
    const diff = Math.floor((Date.now() - date.getTime()) / 60000);
    if (diff < 60) return `${diff}분 전`;
    if (diff < 1440) return `${Math.floor(diff / 60)}시간 전`;
    return `${Math.floor(diff / 1440)}일 전`;
  };

  const getImageUrl = () => article.imageURL || article.imageUrl || '';
  const getPublishedDate = () => article.newsDate || article.publishedAt || article.createdAt;
  const getSource = () => article.source || '뉴스';
  const getViewCount = () => article.viewCount || 0;

  return (
    <motion.div
      ref={panelRef}
      animate={{ opacity: isDragging ? 0.5 : 1, scale: isDragging ? 0.96 : 1 }}
      transition={{ duration: 0.2 }}
      className="cursor-grab active:cursor-grabbing"
    >
      <Card
        className={`overflow-hidden border transition-all duration-200 hover:shadow-md ${
          isFavorite ? 'border-brand-main-300 bg-brand-main-50' : 'border-gray-200'
        }`}
      >
        <CardContent className="p-3">
          <div className="flex items-center gap-3">
            <div className="flex flex-1 items-center gap-3">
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
                    <span className="text-brand-main-600" title="즐겨찾기 제거">
                      ☆
                    </span>
                  )}
                </div>

                <div className="flex items-center justify-between text-xs text-gray-500">
                  <span className="truncate">{getSource()}</span>
                  <div className="flex items-center gap-2">
                    <span className="flex items-center gap-1">
                      <Eye className="h-3 w-3" />
                      {getViewCount() > 1000
                        ? `${Math.floor(getViewCount() / 1000)}k`
                        : getViewCount()}
                    </span>
                    <span className="flex items-center gap-1">
                      <Clock className="h-3 w-3" />
                      {formatTimeAgo(getPublishedDate())}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}
