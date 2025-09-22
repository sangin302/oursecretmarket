import { Clock, Eye, Heart, TrendingUp } from 'lucide-react';
import type { ReactNode } from 'react';
import { motion } from 'framer-motion';
import type { NewsArticle } from '../types/News';
import { Card, CardContent } from '../../../components/blocks/Card';
import ImageWithFallback from './ImageWithFallback';
import { getCategoryChipClasses, getCategoryLabel } from '../utils/categoryChips';

interface NewsCardProps {
  article: NewsArticle;
  variant?: 'default' | 'featured' | 'compact';
  onClick?: () => void;
  isActive?: boolean;
}

const statusChip = (label: string, className: string, icon?: ReactNode) => (
  <span
    className={`inline-flex items-center gap-1 rounded-full px-2 py-0.5 text-xs font-semibold text-white ${className}`}
  >
    {icon}
    {label}
  </span>
);

export function NewsCard({
  article,
  variant = 'default',
  onClick,
  isActive = false,
}: NewsCardProps) {
  const formatTimeAgo = (dateString: string) => {
    const date = new Date(dateString);
    const now = new Date();
    const diffInMinutes = Math.floor((now.getTime() - date.getTime()) / (1000 * 60));

    if (diffInMinutes < 60) {
      return `${diffInMinutes}분 전`;
    }
    if (diffInMinutes < 1440) {
      return `${Math.floor(diffInMinutes / 60)}시간 전`;
    }
    return `${Math.floor(diffInMinutes / 1440)}일 전`;
  };

  const getImageUrl = () => article.imageURL || article.imageUrl || '';
  const getPublishedDate = () => article.newsDate || article.publishedAt || article.createdAt;
  const getSource = () => article.source || '뉴스';
  const getAuthor = () => article.author || '';
  const getViewCount = () => article.viewCount || 0;
  const getLikeCount = () => article.likeCount || 0;

  const statusBadges = (
    <div className="flex gap-2">
      {article.isBreaking && statusChip('속보', 'bg-red-600')}
      {article.isLive &&
        statusChip(
          '생중계',
          'bg-red-500',
          <span className="h-2 w-2 animate-ping rounded-full bg-white" />,
        )}
      {article.isCrucial && statusChip('주요', 'bg-amber-500', <TrendingUp className="h-3 w-3" />)}
    </div>
  );

  if (variant === 'featured') {
    return (
      <Card
        className="cursor-pointer overflow-hidden border-2 border-amber-200 bg-gradient-to-br from-amber-50 to-yellow-50 transition-all duration-300 hover:shadow-lg"
        onClick={onClick}
      >
        <div className="relative">
          <ImageWithFallback
            src={getImageUrl()}
            alt={article.title}
            className="h-64 w-full object-cover"
          />
          <div className="absolute left-4 top-4">{statusBadges}</div>
        </div>
        <CardContent className="p-6">
          <div className="mb-3 flex items-center gap-2">
            <span className={getCategoryChipClasses(article.category, { interactive: false })}>
              {getCategoryLabel(article.category)}
            </span>
            <span className="text-sm text-gray-500">{getSource()}</span>
          </div>
          <h2 className="hover:text-brand-main-600 mb-3 line-clamp-2 font-semibold transition-colors">
            {article.title}
          </h2>
          <p className="mb-4 line-clamp-3 text-gray-600">{article.summary}</p>
          <div className="flex items-center justify-between text-sm text-gray-500">
            <div className="flex items-center gap-4">
              <div className="flex items-center gap-1">
                <Clock className="h-4 w-4" />
                {formatTimeAgo(getPublishedDate())}
              </div>
              <div className="flex items-center gap-1">
                <Eye className="h-4 w-4" />
                {getViewCount().toLocaleString()}
              </div>
              <div className="flex items-center gap-1">
                <Heart className="h-4 w-4" />
                {getLikeCount().toLocaleString()}
              </div>
            </div>
            <span className="text-gray-400">{getAuthor()}</span>
          </div>
        </CardContent>
      </Card>
    );
  }

  if (variant === 'compact') {
    return (
      <motion.div whileHover={{ y: -1 }} transition={{ duration: 0.2 }}>
        <Card
          className={`cursor-pointer overflow-hidden transition-all duration-300 ${
            isActive ? 'shadow-lg ring-2 ring-brand-main-500/30' : 'hover:shadow-md'
          }`}
          onClick={onClick}
        >
          <div className="relative">
            <ImageWithFallback
              src={getImageUrl()}
              alt={article.title}
              className="h-32 w-full object-cover"
            />
            <div className="absolute left-2 top-2">{statusBadges}</div>
          </div>
          <CardContent className="p-3">
            <div className="mb-2 flex items-center gap-1">
              <span className={getCategoryChipClasses(article.category, { interactive: false })}>
                {getCategoryLabel(article.category)}
              </span>
            </div>
            <h3 className="hover:text-brand-main-600 mb-2 line-clamp-2 text-sm font-medium transition-colors">
              {article.title}
            </h3>
            <div className="flex items-center justify-between text-xs text-gray-500">
              <span className="truncate">{getSource()}</span>
              <div className="flex items-center gap-1">
                <Clock className="h-2 w-2" />
                {formatTimeAgo(getPublishedDate())}
              </div>
            </div>
          </CardContent>
        </Card>
      </motion.div>
    );
  }

  return (
    <motion.div whileHover={{ y: -2 }} transition={{ duration: 0.2 }}>
      <Card
        className={`cursor-pointer overflow-hidden transition-all duration-300 ${
          isActive ? 'shadow-xl ring-2 ring-brand-main-500/50' : 'hover:shadow-lg'
        }`}
        onClick={onClick}
      >
        <div className="relative">
          <ImageWithFallback
            src={getImageUrl()}
            alt={article.title}
            className="h-48 w-full object-cover"
          />
          <div className="absolute left-3 top-3">{statusBadges}</div>
        </div>
        <CardContent className="p-4">
          <div className="mb-2 flex items-center gap-2">
            <span className={getCategoryChipClasses(article.category, { interactive: false })}>
              {getCategoryLabel(article.category)}
            </span>
            <span className="text-sm text-gray-500">{getSource()}</span>
          </div>
          <h3 className="hover:text-brand-main-600 mb-2 line-clamp-2 font-semibold transition-colors">
            {article.title}
          </h3>
          <p className="mb-3 line-clamp-2 text-sm text-gray-600">{article.summary}</p>
          <div className="flex items-center justify-between text-sm text-gray-500">
            <div className="flex items-center gap-3">
              <div className="flex items-center gap-1">
                <Clock className="h-3 w-3" />
                {formatTimeAgo(getPublishedDate())}
              </div>
              <div className="flex items-center gap-1">
                <Eye className="h-3 w-3" />
                {getViewCount() > 1000 ? `${Math.floor(getViewCount() / 1000)}k` : getViewCount()}
              </div>
              <div className="flex items-center gap-1">
                <Heart className="h-3 w-3" />
                {getLikeCount().toLocaleString()}
              </div>
            </div>
            <span className="text-xs text-gray-400">{getAuthor()}</span>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}
