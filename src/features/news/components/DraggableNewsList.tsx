import { DraggableNewsItem } from './DraggableNewsItem';
import type { NewsArticle } from '../types/news.models';

interface DraggableNewsListProps {
  articles: NewsArticle[];
  title?: string;
  favoriteIds?: string[];
}

export function DraggableNewsList({
  articles,
  title = '기사 목록',
  favoriteIds = [],
}: DraggableNewsListProps) {
  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h3 className="font-semibold text-gray-900">{title}</h3>
        <span className="text-sm text-gray-500">{articles.length}개 기사</span>
      </div>

      <div className="max-h-96 space-y-2 overflow-y-auto pr-1">
        {articles.map((article, index) => (
          <DraggableNewsItem
            key={article.id}
            article={article}
            index={index}
            isFavorite={favoriteIds.includes(article.id)}
          />
        ))}
      </div>
    </div>
  );
}
