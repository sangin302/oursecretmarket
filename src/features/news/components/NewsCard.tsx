import { Badge, Clock, Eye, Heart, TrendingUp } from 'lucide-react';

import { motion } from 'framer-motion';
import type { NewsArticle } from '../types/News';
import { Card, CardContent } from '../../../components/blocks/Card';
import ImageWithFallback from './ImageWithFallback';

interface NewsCardProps {
  article: NewsArticle;
  variant?: 'default' | 'featured' | 'compact';
  onClick?: () => void;
  isActive?: boolean;
}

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
    } else if (diffInMinutes < 1440) {
      return `${Math.floor(diffInMinutes / 60)}시간 전`;
    } else {
      return `${Math.floor(diffInMinutes / 1440)}일 전`;
    }
  };

  // API 필드 매핑 헬퍼 함수들
  const getImageUrl = () => article.imageURL || article.imageUrl || '';
  const getPublishedDate = () => article.newsDate || article.publishedAt || article.createdAt;
  const getSource = () => article.source || '뉴스';
  const getAuthor = () => article.author || '';
  const getViewCount = () => article.viewCount || 0;
  const getLikeCount = () => article.likeCount || 0;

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
          <div className="absolute left-4 top-4 flex gap-2">
            {article.isBreaking && (
              <Badge className="animate-pulse bg-red-600 text-white">속보</Badge>
            )}
            {article.isLive && (
              <Badge className="flex items-center gap-1 bg-red-600 text-white">
                <div className="h-2 w-2 animate-ping rounded-full bg-white"></div>
                실시간
              </Badge>
            )}
            {article.isCrucial && (
              <Badge className="flex items-center gap-1 bg-amber-500 text-white">
                <TrendingUp className="h-3 w-3" />
                크루셜
              </Badge>
            )}
          </div>
        </div>
        <CardContent className="p-6">
          <div className="mb-3 flex items-center gap-2">
            <Badge className={getCategoryColor(article.category)}>
              {getCategoryName(article.category)}
            </Badge>
            <span className="text-sm text-gray-500">{getSource()}</span>
          </div>
          <h2 className="mb-3 line-clamp-2 font-semibold transition-colors hover:text-blue-600">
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
            isActive ? 'shadow-lg ring-2 ring-blue-500 ring-opacity-30' : 'hover:shadow-md'
          }`}
          onClick={onClick}
        >
          <div className="relative">
            <ImageWithFallback
              src={getImageUrl()}
              alt={article.title}
              className="h-32 w-full object-cover"
            />
            <div className="absolute left-2 top-2 flex gap-1">
              {article.isBreaking && (
                <Badge className="animate-pulse bg-red-600 text-xs text-white">속보</Badge>
              )}
              {article.isLive && (
                <Badge className="flex items-center gap-1 bg-red-600 text-xs text-white">
                  <div className="h-1 w-1 animate-ping rounded-full bg-white"></div>
                  실시간
                </Badge>
              )}
              {article.isCrucial && (
                <Badge className="flex items-center gap-1 bg-amber-500 text-xs text-white">
                  <TrendingUp className="h-2 w-2" />
                  크루셜
                </Badge>
              )}
            </div>
          </div>
          <CardContent className="p-3">
            <div className="mb-2 flex items-center gap-1">
              <Badge className={`text-xs ${getCategoryColor(article.category)}`}>
                {getCategoryName(article.category)}
              </Badge>
            </div>
            <h3 className="mb-2 line-clamp-2 text-sm font-medium transition-colors hover:text-blue-600">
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
          isActive ? 'shadow-xl ring-2 ring-blue-500 ring-opacity-50' : 'hover:shadow-lg'
        }`}
        onClick={onClick}
      >
        <div className="relative">
          <ImageWithFallback
            src={getImageUrl()}
            alt={article.title}
            className="h-48 w-full object-cover"
          />
          <div className="absolute left-3 top-3 flex gap-2">
            {article.isBreaking && (
              <Badge className="animate-pulse bg-red-600 text-white">속보</Badge>
            )}
            {article.isLive && (
              <Badge className="flex items-center gap-1 bg-red-600 text-white">
                <div className="h-2 w-2 animate-ping rounded-full bg-white"></div>
                실시간
              </Badge>
            )}
            {article.isCrucial && (
              <Badge className="flex items-center gap-1 bg-amber-500 text-white">
                <TrendingUp className="h-3 w-3" />
                크루셜
              </Badge>
            )}
          </div>
        </div>
        <CardContent className="p-4">
          <div className="mb-2 flex items-center gap-2">
            <Badge className={getCategoryColor(article.category)}>
              {getCategoryName(article.category)}
            </Badge>
            <span className="text-sm text-gray-500">{getSource()}</span>
          </div>
          <h3 className="mb-2 line-clamp-2 font-semibold transition-colors hover:text-blue-600">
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
                {getViewCount() > 1000
                  ? `${Math.floor(getViewCount() / 1000)}k`
                  : getViewCount()}
              </div>
            </div>
            <span className="text-xs text-gray-400">{getAuthor()}</span>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}
