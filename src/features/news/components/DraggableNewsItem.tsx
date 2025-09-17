import { useDrag } from 'react-dnd';
import { Clock, Eye, TrendingUp, GripVertical, Badge } from 'lucide-react';
import { motion } from 'framer-motion';
import type { NewsArticle } from '../types/News';
import { Card, CardContent } from '../../../components/blocks/Card';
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

  // API 필드 매핑 헬퍼 함수들
  const getImageUrl = () => article.imageURL || article.imageUrl || '';
  const getPublishedDate = () => article.newsDate || article.publishedAt || article.createdAt;
  const getSource = () => article.source || '뉴스';
  const getViewCount = () => article.viewCount || 0;

  const getCategoryColor = (category: string) => {
    switch (category) {
      case 'ECONOMIES':
        return 'bg-blue-100 text-blue-800';
      case 'SECURITIES':
        return 'bg-green-100 text-green-800';
      case 'REAL_ESTATES':
        return 'bg-orange-100 text-orange-800';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  const getCategoryName = (category: string) => {
    switch (category) {
      case 'ECONOMIES':
        return '경제';
      case 'SECURITIES':
        return '증권';
      case 'REAL_ESTATES':
        return '부동산';
      default:
        return '뉴스';
    }
  };

  return (
    <motion.div
      ref={panelRef}
      animate={{ opacity: isDragging ? 0.5 : 1, scale: isDragging ? 0.96 : 1 }}
      transition={{ duration: 0.2 }}
      className="cursor-grab active:cursor-grabbing"
    >
      <Card
        className={`overflow-hidden border transition-all duration-200 hover:shadow-md ${
          isFavorite ? 'border-blue-300 bg-blue-50' : 'border-gray-200'
        }`}
      >
        <CardContent className="p-3">
          <div className="flex gap-3">
            {/* 드래그 핸들 */}
            <div className="grid h-6 w-6 flex-shrink-0 place-items-center rounded-md bg-gray-100 text-gray-500">
              <GripVertical className="h-4 w-4" />
            </div>

            {/* 썸네일 */}
            {/* <div className="flex-shrink-0">
              <ImageWithFallback
                src={article.imageUrl}
                alt={article.title}
                className="h-12 w-16 rounded object-cover"
              />
            </div> */}

            {/* 콘텐츠 */}
            <div className="min-w-0 flex-1">
              <div className="mb-1 flex items-center gap-2">
                <Badge className={`text-xs ${getCategoryColor(article.category)}`}>
                  {getCategoryName(article.category)}
                </Badge>
                {article.isBreaking && (
                  <Badge className="animate-pulse bg-red-600 text-xs text-white">속보</Badge>
                )}
                {article.isCrucial && (
                  <Badge className="flex items-center gap-1 bg-amber-500 text-xs text-white">
                    <TrendingUp className="h-2 w-2" />
                    크루셜
                  </Badge>
                )}
              </div>

              <div className="mb-1 flex items-start gap-2">
                <h3 className="line-clamp-2 flex-1 text-sm font-medium text-gray-900">
                  {article.title}
                </h3>
                {isFavorite && (
                  <span className="text-blue-600" title="즐겨찾기에 추가됨">
                    ⭐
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
        </CardContent>
      </Card>
    </motion.div>
  );
}
